import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { ClasseOption, EmploiDuTemps, EmploiDuTempsEnseignant, EmploiDuTempsRequest } from './emploi-du-temps.model';

@Injectable({ providedIn: 'root' })
export class EmploiDuTempsService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  private readonly emploiUrl = this.applicationConfigService.getEndpointFor('api/emploi-du-temps');
  private readonly classeUrl = this.applicationConfigService.getEndpointFor('api/classes');
  private readonly enseignantUrl = this.applicationConfigService.getEndpointFor('api/enseignants');

  list(): Observable<EmploiDuTemps[]> {
    return this.http.get<EmploiDuTemps[]>(this.emploiUrl);
  }

  listClasses(): Observable<ClasseOption[]> {
    return this.http.get<ClasseOption[]>(this.classeUrl);
  }

  listEnseignants(): Observable<EmploiDuTempsEnseignant[]> {
    return this.http.get<EmploiDuTempsEnseignant[]>(this.enseignantUrl);
  }

  create(request: EmploiDuTempsRequest): Observable<EmploiDuTemps> {
    return this.http.post<EmploiDuTemps>(this.emploiUrl, this.toBody(request));
  }

  update(id: number, request: EmploiDuTempsRequest): Observable<EmploiDuTemps> {
    return this.http.put<EmploiDuTemps>(`${this.emploiUrl}/${id}`, { id, ...this.toBody(request) });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.emploiUrl}/${id}`);
  }

  private toBody(request: EmploiDuTempsRequest): Record<string, unknown> {
    return {
      jour: request.jour,
      heureDebut: request.heureDebut,
      heureFin: request.heureFin,
      salle: request.salle ?? null,
      matiere: { id: request.matiereId },
      classe: { id: request.classeId },
      enseignant: request.enseignantId === null || request.enseignantId === undefined ? null : { id: request.enseignantId },
    };
  }
}
