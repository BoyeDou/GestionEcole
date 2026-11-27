import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { IAttachment, IContact, IConversation, IMessage, IMessagePage, IRecipient } from './messagerie.model';

@Injectable({ providedIn: 'root' })
export class MessagerieService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/messages');

  conversations(): Observable<IConversation[]> {
    return this.http.get<IConversation[]>(`${this.resourceUrl}/conversations`);
  }

  createDirect(login: string): Observable<IConversation> {
    return this.http.post<IConversation>(`${this.resourceUrl}/conversations/direct`, { login });
  }

  createGroup(nom: string, membres: string[]): Observable<IConversation> {
    return this.http.post<IConversation>(`${this.resourceUrl}/conversations/group`, { nom, membres });
  }

  conversation(id: number, before?: number, size = 30): Observable<IMessagePage> {
    const params: Record<string, string> = { size: String(size) };
    if (before) {
      params['before'] = String(before);
    }
    return this.http.get<IMessagePage>(`${this.resourceUrl}/conversations/${id}`, { params });
  }

  send(conversationId: number, contenu: string, attachmentId?: number | null): Observable<IMessage> {
    return this.http.post<IMessage>(`${this.resourceUrl}/conversations/${conversationId}/messages`, {
      contenu,
      attachmentId: attachmentId ?? null,
    });
  }

  uploadAttachment(conversationId: number, file: File): Observable<IAttachment> {
    const body = new FormData();
    body.append('conversationId', String(conversationId));
    body.append('file', file);
    return this.http.post<IAttachment>(`${this.resourceUrl}/attachments`, body);
  }

  downloadAttachment(id: number): Observable<Blob> {
    return this.http.get(`${this.resourceUrl}/attachments/${id}`, { responseType: 'blob' });
  }

  markRead(id: number): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/conversations/${id}/read`, {});
  }

  deleteConversation(id: number): Observable<unknown> {
    return this.http.delete<unknown>(`${this.resourceUrl}/conversations/${id}`);
  }

  unreadCount(): Observable<{ count: number }> {
    return this.http.get<{ count: number }>(`${this.resourceUrl}/unread-count`);
  }

  recipients(q: string): Observable<IRecipient[]> {
    return this.http.get<IRecipient[]>(`${this.resourceUrl}/recipients`, { params: { q } });
  }

  contacts(): Observable<IContact[]> {
    return this.http.get<IContact[]>(`${this.resourceUrl}/contacts`);
  }

  incomingRequests(): Observable<IContact[]> {
    return this.http.get<IContact[]>(`${this.resourceUrl}/contacts/requests`);
  }

  sentRequests(): Observable<IContact[]> {
    return this.http.get<IContact[]>(`${this.resourceUrl}/contacts/requests/sent`);
  }

  requestContact(login: string): Observable<IContact> {
    return this.http.post<IContact>(`${this.resourceUrl}/contacts/requests`, { login });
  }

  acceptRequest(id: number): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/contacts/requests/${id}/accept`, {});
  }

  declineRequest(id: number): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/contacts/requests/${id}/decline`, {});
  }

  block(login: string): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/contacts/${encodeURIComponent(login)}/block`, {});
  }

  removeContact(login: string): Observable<unknown> {
    return this.http.delete<unknown>(`${this.resourceUrl}/contacts/${encodeURIComponent(login)}`);
  }
}
