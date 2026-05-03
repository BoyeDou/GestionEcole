import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAnneeScolaire, NewAnneeScolaire } from '../annee-scolaire.model';

export type PartialUpdateAnneeScolaire = Partial<IAnneeScolaire> & Pick<IAnneeScolaire, 'id'>;

type RestOf<T extends IAnneeScolaire | NewAnneeScolaire> = Omit<T, 'datedebut' | 'datefin'> & {
  datedebut?: string | null;
  datefin?: string | null;
};

export type RestAnneeScolaire = RestOf<IAnneeScolaire>;

export type NewRestAnneeScolaire = RestOf<NewAnneeScolaire>;

export type PartialUpdateRestAnneeScolaire = RestOf<PartialUpdateAnneeScolaire>;

@Injectable()
export class AnneeScolairesService {
  readonly anneeScolairesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly anneeScolairesResource = httpResource<RestAnneeScolaire[]>(() => {
    const params = this.anneeScolairesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of anneeScolaire that have been fetched. It is updated when the anneeScolairesResource emits a new value.
   * In case of error while fetching the anneeScolaires, the signal is set to an empty array.
   */
  readonly anneeScolaires = computed(() =>
    (this.anneeScolairesResource.hasValue() ? this.anneeScolairesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/annee-scolaires');

  protected convertValueFromServer(restAnneeScolaire: RestAnneeScolaire): IAnneeScolaire {
    return {
      ...restAnneeScolaire,
      datedebut: restAnneeScolaire.datedebut ? dayjs(restAnneeScolaire.datedebut) : undefined,
      datefin: restAnneeScolaire.datefin ? dayjs(restAnneeScolaire.datefin) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class AnneeScolaireService extends AnneeScolairesService {
  protected readonly http = inject(HttpClient);

  create(anneeScolaire: NewAnneeScolaire): Observable<IAnneeScolaire> {
    const copy = this.convertValueFromClient(anneeScolaire);
    return this.http.post<RestAnneeScolaire>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(anneeScolaire: IAnneeScolaire): Observable<IAnneeScolaire> {
    const copy = this.convertValueFromClient(anneeScolaire);
    return this.http
      .put<RestAnneeScolaire>(`${this.resourceUrl}/${encodeURIComponent(this.getAnneeScolaireIdentifier(anneeScolaire))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(anneeScolaire: PartialUpdateAnneeScolaire): Observable<IAnneeScolaire> {
    const copy = this.convertValueFromClient(anneeScolaire);
    return this.http
      .patch<RestAnneeScolaire>(`${this.resourceUrl}/${encodeURIComponent(this.getAnneeScolaireIdentifier(anneeScolaire))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IAnneeScolaire> {
    return this.http
      .get<RestAnneeScolaire>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IAnneeScolaire[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAnneeScolaire[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAnneeScolaireIdentifier(anneeScolaire: Pick<IAnneeScolaire, 'id'>): number {
    return anneeScolaire.id;
  }

  compareAnneeScolaire(o1: Pick<IAnneeScolaire, 'id'> | null, o2: Pick<IAnneeScolaire, 'id'> | null): boolean {
    return o1 && o2 ? this.getAnneeScolaireIdentifier(o1) === this.getAnneeScolaireIdentifier(o2) : o1 === o2;
  }

  addAnneeScolaireToCollectionIfMissing<Type extends Pick<IAnneeScolaire, 'id'>>(
    anneeScolaireCollection: Type[],
    ...anneeScolairesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const anneeScolaires: Type[] = anneeScolairesToCheck.filter(isPresent);
    if (anneeScolaires.length > 0) {
      const anneeScolaireCollectionIdentifiers = anneeScolaireCollection.map(anneeScolaireItem =>
        this.getAnneeScolaireIdentifier(anneeScolaireItem),
      );
      const anneeScolairesToAdd = anneeScolaires.filter(anneeScolaireItem => {
        const anneeScolaireIdentifier = this.getAnneeScolaireIdentifier(anneeScolaireItem);
        if (anneeScolaireCollectionIdentifiers.includes(anneeScolaireIdentifier)) {
          return false;
        }
        anneeScolaireCollectionIdentifiers.push(anneeScolaireIdentifier);
        return true;
      });
      return [...anneeScolairesToAdd, ...anneeScolaireCollection];
    }
    return anneeScolaireCollection;
  }

  protected convertValueFromClient<T extends IAnneeScolaire | NewAnneeScolaire | PartialUpdateAnneeScolaire>(anneeScolaire: T): RestOf<T> {
    return {
      ...anneeScolaire,
      datedebut: anneeScolaire.datedebut?.format(DATE_FORMAT) ?? null,
      datefin: anneeScolaire.datefin?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestAnneeScolaire): IAnneeScolaire {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestAnneeScolaire[]): IAnneeScolaire[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
