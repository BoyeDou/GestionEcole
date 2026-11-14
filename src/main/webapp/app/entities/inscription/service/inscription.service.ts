import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IClasse } from 'app/entities/classe/classe.model';
import { IEleve } from 'app/entities/eleve/eleve.model';
import { IInscription, NewInscription } from '../inscription.model';

export type PartialUpdateInscription = Partial<IInscription> & Pick<IInscription, 'id'>;

type RestOf<T extends IInscription | NewInscription> = Omit<T, 'dateinscription'> & {
  dateinscription?: string | null;
};

export type RestInscription = RestOf<IInscription>;

export type NewRestInscription = RestOf<NewInscription>;

export type PartialUpdateRestInscription = RestOf<PartialUpdateInscription>;

@Injectable()
export class InscriptionsService {
  readonly inscriptionsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly inscriptionsResource = httpResource<RestInscription[]>(() => {
    const params = this.inscriptionsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of inscription that have been fetched. It is updated when the inscriptionsResource emits a new value.
   * In case of error while fetching the inscriptions, the signal is set to an empty array.
   */
  readonly inscriptions = computed(() =>
    (this.inscriptionsResource.hasValue() ? this.inscriptionsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/inscriptions');

  protected convertValueFromServer(restInscription: RestInscription): IInscription {
    return {
      ...restInscription,
      dateinscription: restInscription.dateinscription ? dayjs(restInscription.dateinscription) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class InscriptionService extends InscriptionsService {
  protected readonly http = inject(HttpClient);

  create(inscription: NewInscription): Observable<IInscription> {
    const copy = this.convertValueFromClient(inscription);
    return this.http.post<RestInscription>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(inscription: IInscription): Observable<IInscription> {
    const copy = this.convertValueFromClient(inscription);
    return this.http
      .put<RestInscription>(`${this.resourceUrl}/${encodeURIComponent(this.getInscriptionIdentifier(inscription))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(inscription: PartialUpdateInscription): Observable<IInscription> {
    const copy = this.convertValueFromClient(inscription);
    return this.http
      .patch<RestInscription>(`${this.resourceUrl}/${encodeURIComponent(this.getInscriptionIdentifier(inscription))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IInscription> {
    return this.http
      .get<RestInscription>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IInscription[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestInscription[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getInscriptionIdentifier(inscription: Pick<IInscription, 'id'>): number {
    return inscription.id;
  }

  compareInscription(o1: Pick<IInscription, 'id'> | null, o2: Pick<IInscription, 'id'> | null): boolean {
    return o1 && o2 ? this.getInscriptionIdentifier(o1) === this.getInscriptionIdentifier(o2) : o1 === o2;
  }

  addInscriptionToCollectionIfMissing<Type extends Pick<IInscription, 'id'>>(
    inscriptionCollection: Type[],
    ...inscriptionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const inscriptions: Type[] = inscriptionsToCheck.filter(isPresent);
    if (inscriptions.length > 0) {
      const inscriptionCollectionIdentifiers = inscriptionCollection.map(inscriptionItem => this.getInscriptionIdentifier(inscriptionItem));
      const inscriptionsToAdd = inscriptions.filter(inscriptionItem => {
        const inscriptionIdentifier = this.getInscriptionIdentifier(inscriptionItem);
        if (inscriptionCollectionIdentifiers.includes(inscriptionIdentifier)) {
          return false;
        }
        inscriptionCollectionIdentifiers.push(inscriptionIdentifier);
        return true;
      });
      return [...inscriptionsToAdd, ...inscriptionCollection];
    }
    return inscriptionCollection;
  }

  protected convertValueFromClient<T extends IInscription | NewInscription | PartialUpdateInscription>(inscription: T): RestOf<T> {
    return {
      ...inscription,
      dateinscription: inscription.dateinscription?.format(DATE_FORMAT) ?? null,
      // La liste des classes renvoie une vue enrichie (matieres, eleves, effectif) qui ne
      // correspond pas a l'entite JPA : on ne transmet que l'identifiant des relations.
      classe: inscription.classe ? ({ id: inscription.classe.id } as IClasse) : inscription.classe,
      eleve: inscription.eleve ? ({ id: inscription.eleve.id } as IEleve) : inscription.eleve,
    } as RestOf<T>;
  }

  protected convertResponseFromServer(res: RestInscription): IInscription {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestInscription[]): IInscription[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
