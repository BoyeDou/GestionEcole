import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

@Injectable({ providedIn: 'root' })
export class BulletinPdfService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/bulletins');

  telecharger(eleveId: number, semestre: number): Observable<Blob> {
    return this.http.get(`${this.resourceUrl}/pdf`, {
      params: { eleveId, semestre },
      responseType: 'blob',
    });
  }
}
