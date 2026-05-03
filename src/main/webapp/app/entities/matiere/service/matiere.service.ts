import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IMatiere, NewMatiere } from '../matiere.model';

export type PartialUpdateMatiere = Partial<IMatiere> & Pick<IMatiere, 'id'>;

@Injectable()
export class MatieresService {
  readonly matieresParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly matieresResource = httpResource<IMatiere[]>(() => {
    const params = this.matieresParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of matiere that have been fetched. It is updated when the matieresResource emits a new value.
   * In case of error while fetching the matieres, the signal is set to an empty array.
   */
  readonly matieres = computed(() => (this.matieresResource.hasValue() ? this.matieresResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/matieres');
}

@Injectable({ providedIn: 'root' })
export class MatiereService extends MatieresService {
  protected readonly http = inject(HttpClient);

  create(matiere: NewMatiere): Observable<IMatiere> {
    return this.http.post<IMatiere>(this.resourceUrl, matiere);
  }

  update(matiere: IMatiere): Observable<IMatiere> {
    return this.http.put<IMatiere>(`${this.resourceUrl}/${encodeURIComponent(this.getMatiereIdentifier(matiere))}`, matiere);
  }

  partialUpdate(matiere: PartialUpdateMatiere): Observable<IMatiere> {
    return this.http.patch<IMatiere>(`${this.resourceUrl}/${encodeURIComponent(this.getMatiereIdentifier(matiere))}`, matiere);
  }

  find(id: number): Observable<IMatiere> {
    return this.http.get<IMatiere>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IMatiere[]>> {
    const options = createRequestOption(req);
    return this.http.get<IMatiere[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getMatiereIdentifier(matiere: Pick<IMatiere, 'id'>): number {
    return matiere.id;
  }

  compareMatiere(o1: Pick<IMatiere, 'id'> | null, o2: Pick<IMatiere, 'id'> | null): boolean {
    return o1 && o2 ? this.getMatiereIdentifier(o1) === this.getMatiereIdentifier(o2) : o1 === o2;
  }

  addMatiereToCollectionIfMissing<Type extends Pick<IMatiere, 'id'>>(
    matiereCollection: Type[],
    ...matieresToCheck: (Type | null | undefined)[]
  ): Type[] {
    const matieres: Type[] = matieresToCheck.filter(isPresent);
    if (matieres.length > 0) {
      const matiereCollectionIdentifiers = matiereCollection.map(matiereItem => this.getMatiereIdentifier(matiereItem));
      const matieresToAdd = matieres.filter(matiereItem => {
        const matiereIdentifier = this.getMatiereIdentifier(matiereItem);
        if (matiereCollectionIdentifiers.includes(matiereIdentifier)) {
          return false;
        }
        matiereCollectionIdentifiers.push(matiereIdentifier);
        return true;
      });
      return [...matieresToAdd, ...matiereCollection];
    }
    return matiereCollection;
  }
}
