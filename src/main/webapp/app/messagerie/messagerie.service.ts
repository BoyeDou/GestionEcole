import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { IConversation, IMessage, IRecipient } from './messagerie.model';

@Injectable({ providedIn: 'root' })
export class MessagerieService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/messages');

  conversations(): Observable<IConversation[]> {
    return this.http.get<IConversation[]>(this.resourceUrl);
  }

  conversation(login: string): Observable<IMessage[]> {
    return this.http.get<IMessage[]>(`${this.resourceUrl}/with/${encodeURIComponent(login)}`);
  }

  send(destinataireLogin: string, contenu: string): Observable<IMessage> {
    return this.http.post<IMessage>(this.resourceUrl, { destinataireLogin, contenu });
  }

  markRead(login: string): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/with/${encodeURIComponent(login)}/read`, {});
  }

  unreadCount(): Observable<{ count: number }> {
    return this.http.get<{ count: number }>(`${this.resourceUrl}/unread-count`);
  }

  recipients(q: string): Observable<IRecipient[]> {
    return this.http.get<IRecipient[]>(`${this.resourceUrl}/recipients`, { params: { q } });
  }
}
