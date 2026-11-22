import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IEleve, NewEleve } from '../eleve.model';

export type PartialUpdateEleve = Partial<IEleve> & Pick<IEleve, 'id'>;

type RestOf<T extends IEleve | NewEleve> = Omit<T, 'datnaiss'> & {
  datnaiss?: string | null;
};

export type RestEleve = RestOf<IEleve>;

export type NewRestEleve = RestOf<NewEleve>;

export type PartialUpdateRestEleve = RestOf<PartialUpdateEleve>;

@Injectable()
export class ElevesService {
  readonly elevesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly elevesResource = httpResource<RestEleve[]>(() => {
    const params = this.elevesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of eleve that have been fetched. It is updated when the elevesResource emits a new value.
   * In case of error while fetching the eleves, the signal is set to an empty array.
   */
  readonly eleves = computed(() =>
    (this.elevesResource.hasValue() ? this.elevesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/eleves');

  protected convertValueFromServer(restEleve: RestEleve): IEleve {
    return {
      ...restEleve,
      datnaiss: restEleve.datnaiss ? dayjs(restEleve.datnaiss) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class EleveService extends ElevesService {
  protected readonly http = inject(HttpClient);

  create(eleve: NewEleve): Observable<IEleve> {
    const copy = this.convertValueFromClient(eleve);
    return this.http.post<RestEleve>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(eleve: IEleve): Observable<IEleve> {
    const copy = this.convertValueFromClient(eleve);
    return this.http
      .put<RestEleve>(`${this.resourceUrl}/${encodeURIComponent(this.getEleveIdentifier(eleve))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(eleve: PartialUpdateEleve): Observable<IEleve> {
    const copy = this.convertValueFromClient(eleve);
    return this.http
      .patch<RestEleve>(`${this.resourceUrl}/${encodeURIComponent(this.getEleveIdentifier(eleve))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IEleve> {
    return this.http.get<RestEleve>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IEleve[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestEleve[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  restaurer(id: number): Observable<IEleve> {
    return this.http
      .put<RestEleve>(`${this.resourceUrl}/${encodeURIComponent(id)}/restaurer`, {})
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  exportCsv(inclureArchives = false): Observable<Blob> {
    return this.http.get(`${this.resourceUrl}/export`, {
      params: { inclureArchives },
      responseType: 'blob',
    });
  }

  getEleveIdentifier(eleve: Pick<IEleve, 'id'>): number {
    return eleve.id;
  }

  compareEleve(o1: Pick<IEleve, 'id'> | null, o2: Pick<IEleve, 'id'> | null): boolean {
    return o1 && o2 ? this.getEleveIdentifier(o1) === this.getEleveIdentifier(o2) : o1 === o2;
  }

  addEleveToCollectionIfMissing<Type extends Pick<IEleve, 'id'>>(
    eleveCollection: Type[],
    ...elevesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const eleves: Type[] = elevesToCheck.filter(isPresent);
    if (eleves.length > 0) {
      const eleveCollectionIdentifiers = eleveCollection.map(eleveItem => this.getEleveIdentifier(eleveItem));
      const elevesToAdd = eleves.filter(eleveItem => {
        const eleveIdentifier = this.getEleveIdentifier(eleveItem);
        if (eleveCollectionIdentifiers.includes(eleveIdentifier)) {
          return false;
        }
        eleveCollectionIdentifiers.push(eleveIdentifier);
        return true;
      });
      return [...elevesToAdd, ...eleveCollection];
    }
    return eleveCollection;
  }

  protected convertValueFromClient<T extends IEleve | NewEleve | PartialUpdateEleve>(eleve: T): RestOf<T> {
    return {
      ...eleve,
      datnaiss: eleve.datnaiss?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestEleve): IEleve {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestEleve[]): IEleve[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
