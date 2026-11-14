import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { PublicationSemestre } from 'app/mon-espace/mon-espace.model';

@Injectable({ providedIn: 'root' })
export class BulletinPublicationService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/bulletin-publications');

  getAll(): Observable<PublicationSemestre[]> {
    return this.http.get<PublicationSemestre[]>(this.resourceUrl);
  }

  setPublication(semestre: number, publie: boolean): Observable<PublicationSemestre> {
    return this.http.put<PublicationSemestre>(`${this.resourceUrl}/${semestre}`, { publie });
  }
}
