import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { IClasse } from 'app/entities/classe/classe.model';

import { IAnnonce, IAnnonceRequest } from './annonce.model';

@Injectable({ providedIn: 'root' })
export class AnnonceService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/annonces');

  list(): Observable<IAnnonce[]> {
    return this.http.get<IAnnonce[]>(this.resourceUrl);
  }

  listAdmin(): Observable<IAnnonce[]> {
    return this.http.get<IAnnonce[]>(`${this.resourceUrl}/admin`);
  }

  create(payload: IAnnonceRequest): Observable<IAnnonce> {
    return this.http.post<IAnnonce>(this.resourceUrl, payload);
  }

  update(id: number, payload: IAnnonceRequest): Observable<IAnnonce> {
    return this.http.put<IAnnonce>(`${this.resourceUrl}/${id}`, payload);
  }

  archive(id: number): Observable<unknown> {
    return this.http.delete<unknown>(`${this.resourceUrl}/${id}`);
  }

  classes(): Observable<IClasse[]> {
    return this.http.get<IClasse[]>(this.applicationConfigService.getEndpointFor('api/classes'), {
      params: { size: '200', sort: 'nomclasse,asc' },
    });
  }
}
