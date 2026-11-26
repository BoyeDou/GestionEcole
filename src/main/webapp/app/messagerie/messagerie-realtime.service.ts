import { Injectable, inject } from '@angular/core';

import { Observable, Subject } from 'rxjs';

import { AuthServerProvider } from 'app/core/auth/auth-jwt.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';

export interface IMessagingEvent {
  type: string;
  payload: unknown;
}

/**
 * Flux temps reel de la messagerie (Server-Sent Events).
 *
 * <p>Le flux est ouvert avec un `fetch` authentifie par le jeton JWT, ce qui evite
 * de placer le jeton dans l'URL. La connexion est retablie automatiquement avec
 * un delai croissant en cas de coupure.</p>
 */
@Injectable({ providedIn: 'root' })
export class MessagerieRealtimeService {
  readonly events$: Observable<IMessagingEvent>;

  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly authServerProvider = inject(AuthServerProvider);

  private readonly subject = new Subject<IMessagingEvent>();

  private controller: AbortController | null = null;
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
  private stopped = true;
  private attempts = 0;

  constructor() {
    this.events$ = this.subject.asObservable();
  }

  start(): void {
    if (!this.stopped) {
      return;
    }
    this.stopped = false;
    this.attempts = 0;
    void this.connect();
  }

  stop(): void {
    this.stopped = true;
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    this.controller?.abort();
    this.controller = null;
  }

  private async connect(): Promise<void> {
    const token = this.authServerProvider.getToken();
    if (this.stopped || !token) {
      return;
    }
    const controller = new AbortController();
    this.controller = controller;
    try {
      const response = await fetch(`${this.applicationConfigService.getEndpointFor('api/messages')}/stream`, {
        headers: { Accept: 'text/event-stream', Authorization: `Bearer ${token}` },
        cache: 'no-store',
        signal: controller.signal,
      });
      if (!response.ok || !response.body) {
        throw new Error(`Flux indisponible (${response.status})`);
      }
      this.attempts = 0;
      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      let buffer = '';
      while (!controller.signal.aborted) {
        const { value, done } = await reader.read();
        if (done) {
          break;
        }
        buffer += decoder.decode(value, { stream: true });
        buffer = this.consume(buffer);
      }
      await reader.cancel().catch(() => undefined);
    } catch {
      // Coupure reseau ou jeton expire : reconnexion planifiee ci-dessous.
    } finally {
      if (this.controller === controller) {
        this.controller = null;
      }
    }
    this.scheduleReconnect();
  }

  private consume(buffer: string): string {
    let reste = buffer;
    for (;;) {
      const separateur = /\r?\n\r?\n/.exec(reste);
      if (!separateur) {
        return reste;
      }
      this.dispatch(reste.slice(0, separateur.index));
      reste = reste.slice(separateur.index + separateur[0].length);
    }
  }

  private dispatch(frame: string): void {
    let type = 'message';
    const data: string[] = [];
    for (const ligne of frame.split(/\r?\n/)) {
      if (ligne.startsWith(':')) {
        continue;
      }
      if (ligne.startsWith('event:')) {
        type = ligne.slice('event:'.length).trim();
      } else if (ligne.startsWith('data:')) {
        data.push(ligne.slice('data:'.length).trimStart());
      }
    }
    if (type === 'connected' || data.length === 0) {
      return;
    }
    try {
      this.subject.next({ type, payload: JSON.parse(data.join('\n')) });
    } catch {
      // Evenement malformed : ignore pour ne pas interrompre le flux.
    }
  }

  private scheduleReconnect(): void {
    if (this.stopped || this.reconnectTimer) {
      return;
    }
    this.attempts = Math.min(this.attempts + 1, 5);
    const delai = Math.min(1000 * 2 ** (this.attempts - 1), 15000);
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null;
      void this.connect();
    }, delai);
  }
}
