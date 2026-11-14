import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { NotificationInfo } from 'app/mon-espace/mon-espace.model';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/notifications');

  getAll(): Observable<NotificationInfo[]> {
    return this.http.get<NotificationInfo[]>(this.resourceUrl);
  }

  unreadCount(): Observable<{ count: number }> {
    return this.http.get<{ count: number }>(`${this.resourceUrl}/unread-count`);
  }

  markRead(id: number): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/${id}/read`, {});
  }

  markAllRead(): Observable<unknown> {
    return this.http.put<unknown>(`${this.resourceUrl}/read-all`, {});
  }
}
