import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

@Injectable({ providedIn: 'root' })
export class PasswordResetInitService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  save(mail: string, etablissementCode?: string | null): Observable<{}> {
    let params = new HttpParams();
    if (etablissementCode) {
      params = params.set('etablissementCode', etablissementCode);
    }
    return this.http.post(this.applicationConfigService.getEndpointFor('api/account/reset-password/init'), mail, { params });
  }
}
