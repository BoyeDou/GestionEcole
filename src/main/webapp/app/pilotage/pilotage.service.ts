import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { PilotageData } from './pilotage.model';

@Injectable({ providedIn: 'root' })
export class PilotageService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/pilotage');

  get(): Observable<PilotageData> {
    return this.http.get<PilotageData>(this.resourceUrl);
  }

  relancerImpayes(): Observable<{ elevesNotifies: number; facturesImpayees: number }> {
    return this.http.post<{ elevesNotifies: number; facturesImpayees: number }>(
      this.applicationConfigService.getEndpointFor('api/paiements') + '/relances-impayes',
      {},
    );
  }
}
