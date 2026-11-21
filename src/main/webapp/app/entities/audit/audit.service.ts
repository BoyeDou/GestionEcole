import { HttpClient, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { IAuditEvent } from './audit.model';

export interface AuditSearch {
  page: number;
  size: number;
  login?: string;
  action?: string;
  entityType?: string;
}

@Injectable({ providedIn: 'root' })
export class AuditService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/audit-events');

  search(criteria: AuditSearch): Observable<HttpResponse<IAuditEvent[]>> {
    let params: Record<string, string | number> = {
      page: criteria.page,
      size: criteria.size,
      sort: 'eventDate,desc',
    };
    if (criteria.login) {
      params = { ...params, login: criteria.login };
    }
    if (criteria.action) {
      params = { ...params, action: criteria.action };
    }
    if (criteria.entityType) {
      params = { ...params, entityType: criteria.entityType };
    }
    return this.http.get<IAuditEvent[]>(this.resourceUrl, { params, observe: 'response' });
  }
}
