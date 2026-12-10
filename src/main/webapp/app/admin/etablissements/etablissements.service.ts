import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { Etablissement, EtablissementPayload } from 'app/core/etablissement/etablissement.constants';

/**
 * Administration des ecoles : operations reservees au ROLE_SUPER_ADMIN.
 */
@Injectable({ providedIn: 'root' })
export class GestionEtablissementsService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  private get resourceUrl(): string {
    return this.applicationConfigService.getEndpointFor('api/admin/etablissements');
  }

  lister(): Observable<Etablissement[]> {
    return this.http.get<Etablissement[]>(this.resourceUrl);
  }

  creer(etablissement: EtablissementPayload): Observable<Etablissement> {
    return this.http.post<Etablissement>(this.resourceUrl, etablissement);
  }

  modifier(id: number, etablissement: EtablissementPayload): Observable<Etablissement> {
    return this.http.put<Etablissement>(`${this.resourceUrl}/${id}`, etablissement);
  }
}
