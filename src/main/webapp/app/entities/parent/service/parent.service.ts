import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { IParent, NewParent } from '../parent.model';

@Injectable({ providedIn: 'root' })
export class ParentService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/parents');

  query(): Observable<IParent[]> {
    return this.http.get<IParent[]>(this.resourceUrl);
  }

  find(id: number): Observable<IParent> {
    return this.http.get<IParent>(`${this.resourceUrl}/${id}`);
  }

  create(parent: NewParent): Observable<IParent> {
    return this.http.post<IParent>(this.resourceUrl, parent);
  }

  update(parent: IParent): Observable<IParent> {
    return this.http.put<IParent>(`${this.resourceUrl}/${parent.id}`, parent);
  }

  delete(id: number): Observable<unknown> {
    return this.http.delete<unknown>(`${this.resourceUrl}/${id}`);
  }
}
