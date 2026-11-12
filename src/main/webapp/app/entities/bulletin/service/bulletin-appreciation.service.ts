import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

export interface BulletinAppreciationPayload {
  eleveId: number;
  semestre: number;
  moyenne?: number | null;
  appreciation?: string | null;
}

@Injectable({ providedIn: 'root' })
export class BulletinAppreciationService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/bulletins');

  save(payload: BulletinAppreciationPayload): Observable<unknown> {
    return this.http.post(`${this.resourceUrl}/appreciation`, payload);
  }
}
