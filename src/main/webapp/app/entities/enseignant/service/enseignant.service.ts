import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IEnseignant, NewEnseignant } from '../enseignant.model';

export type PartialUpdateEnseignant = Partial<IEnseignant> & Pick<IEnseignant, 'id'>;

type RestOf<T extends IEnseignant | NewEnseignant> = Omit<T, 'datnaiss'> & {
  datnaiss?: string | null;
};

export type RestEnseignant = RestOf<IEnseignant>;

export type NewRestEnseignant = RestOf<NewEnseignant>;

export type PartialUpdateRestEnseignant = RestOf<PartialUpdateEnseignant>;

@Injectable()
export class EnseignantsService {
  readonly enseignantsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly enseignantsResource = httpResource<RestEnseignant[]>(() => {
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
  readonly enseignants = computed(() =>
    (this.enseignantsResource.hasValue() ? this.enseignantsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/enseignants');

  protected convertValueFromServer(restEnseignant: RestEnseignant): IEnseignant {
    return {
      ...restEnseignant,
      datnaiss: restEnseignant.datnaiss ? dayjs(restEnseignant.datnaiss) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class EnseignantService extends EnseignantsService {
  protected readonly http = inject(HttpClient);

  create(enseignant: NewEnseignant): Observable<IEnseignant> {
    const copy = this.convertValueFromClient(enseignant);
    return this.http.post<RestEnseignant>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(enseignant: IEnseignant): Observable<IEnseignant> {
    const copy = this.convertValueFromClient(enseignant);
    return this.http
      .put<RestEnseignant>(`${this.resourceUrl}/${encodeURIComponent(this.getEnseignantIdentifier(enseignant))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(enseignant: PartialUpdateEnseignant): Observable<IEnseignant> {
    const copy = this.convertValueFromClient(enseignant);
    return this.http
      .patch<RestEnseignant>(`${this.resourceUrl}/${encodeURIComponent(this.getEnseignantIdentifier(enseignant))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IEnseignant> {
    return this.http
      .get<RestEnseignant>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IEnseignant[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestEnseignant[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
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

  protected convertValueFromClient<T extends IEnseignant | NewEnseignant | PartialUpdateEnseignant>(enseignant: T): RestOf<T> {
    return {
      ...enseignant,
      datnaiss: enseignant.datnaiss?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestEnseignant): IEnseignant {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestEnseignant[]): IEnseignant[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
