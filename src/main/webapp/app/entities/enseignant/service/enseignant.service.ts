import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IEnseignant, NewEnseignant } from '../enseignant.model';

export type PartialUpdateEnseignant = Partial<IEnseignant> & Pick<IEnseignant, 'id'>;

@Injectable()
export class EnseignantsService {
  readonly enseignantsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly enseignantsResource = httpResource<IEnseignant[]>(() => {
    const params = this.enseignantsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of enseignant that have been fetched. It is updated when the enseignantsResource emits a new value.
   * In case of error while fetching the enseignants, the signal is set to an empty array.
   */
  readonly enseignants = computed(() => (this.enseignantsResource.hasValue() ? this.enseignantsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/enseignants');
}

@Injectable({ providedIn: 'root' })
export class EnseignantService extends EnseignantsService {
  protected readonly http = inject(HttpClient);

  create(enseignant: NewEnseignant): Observable<IEnseignant> {
    return this.http.post<IEnseignant>(this.resourceUrl, enseignant);
  }

  update(enseignant: IEnseignant): Observable<IEnseignant> {
    return this.http.put<IEnseignant>(`${this.resourceUrl}/${encodeURIComponent(this.getEnseignantIdentifier(enseignant))}`, enseignant);
  }

  partialUpdate(enseignant: PartialUpdateEnseignant): Observable<IEnseignant> {
    return this.http.patch<IEnseignant>(`${this.resourceUrl}/${encodeURIComponent(this.getEnseignantIdentifier(enseignant))}`, enseignant);
  }

  find(id: number): Observable<IEnseignant> {
    return this.http.get<IEnseignant>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IEnseignant[]>> {
    const options = createRequestOption(req);
    return this.http.get<IEnseignant[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getEnseignantIdentifier(enseignant: Pick<IEnseignant, 'id'>): number {
    return enseignant.id;
  }

  compareEnseignant(o1: Pick<IEnseignant, 'id'> | null, o2: Pick<IEnseignant, 'id'> | null): boolean {
    return o1 && o2 ? this.getEnseignantIdentifier(o1) === this.getEnseignantIdentifier(o2) : o1 === o2;
  }

  addEnseignantToCollectionIfMissing<Type extends Pick<IEnseignant, 'id'>>(
    enseignantCollection: Type[],
    ...enseignantsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const enseignants: Type[] = enseignantsToCheck.filter(isPresent);
    if (enseignants.length > 0) {
      const enseignantCollectionIdentifiers = enseignantCollection.map(enseignantItem => this.getEnseignantIdentifier(enseignantItem));
      const enseignantsToAdd = enseignants.filter(enseignantItem => {
        const enseignantIdentifier = this.getEnseignantIdentifier(enseignantItem);
        if (enseignantCollectionIdentifiers.includes(enseignantIdentifier)) {
          return false;
        }
        enseignantCollectionIdentifiers.push(enseignantIdentifier);
        return true;
      });
      return [...enseignantsToAdd, ...enseignantCollection];
    }
    return enseignantCollection;
  }
}
