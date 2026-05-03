import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAbsence, NewAbsence } from '../absence.model';

export type PartialUpdateAbsence = Partial<IAbsence> & Pick<IAbsence, 'id'>;

type RestOf<T extends IAbsence | NewAbsence> = Omit<T, 'dateabsence'> & {
  dateabsence?: string | null;
};

export type RestAbsence = RestOf<IAbsence>;

export type NewRestAbsence = RestOf<NewAbsence>;

export type PartialUpdateRestAbsence = RestOf<PartialUpdateAbsence>;

@Injectable()
export class AbsencesService {
  readonly absencesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly absencesResource = httpResource<RestAbsence[]>(() => {
    const params = this.absencesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of absence that have been fetched. It is updated when the absencesResource emits a new value.
   * In case of error while fetching the absences, the signal is set to an empty array.
   */
  readonly absences = computed(() =>
    (this.absencesResource.hasValue() ? this.absencesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/absences');

  protected convertValueFromServer(restAbsence: RestAbsence): IAbsence {
    return {
      ...restAbsence,
      dateabsence: restAbsence.dateabsence ? dayjs(restAbsence.dateabsence) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class AbsenceService extends AbsencesService {
  protected readonly http = inject(HttpClient);

  create(absence: NewAbsence): Observable<IAbsence> {
    const copy = this.convertValueFromClient(absence);
    return this.http.post<RestAbsence>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(absence: IAbsence): Observable<IAbsence> {
    const copy = this.convertValueFromClient(absence);
    return this.http
      .put<RestAbsence>(`${this.resourceUrl}/${encodeURIComponent(this.getAbsenceIdentifier(absence))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(absence: PartialUpdateAbsence): Observable<IAbsence> {
    const copy = this.convertValueFromClient(absence);
    return this.http
      .patch<RestAbsence>(`${this.resourceUrl}/${encodeURIComponent(this.getAbsenceIdentifier(absence))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IAbsence> {
    return this.http
      .get<RestAbsence>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IAbsence[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAbsence[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAbsenceIdentifier(absence: Pick<IAbsence, 'id'>): number {
    return absence.id;
  }

  compareAbsence(o1: Pick<IAbsence, 'id'> | null, o2: Pick<IAbsence, 'id'> | null): boolean {
    return o1 && o2 ? this.getAbsenceIdentifier(o1) === this.getAbsenceIdentifier(o2) : o1 === o2;
  }

  addAbsenceToCollectionIfMissing<Type extends Pick<IAbsence, 'id'>>(
    absenceCollection: Type[],
    ...absencesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const absences: Type[] = absencesToCheck.filter(isPresent);
    if (absences.length > 0) {
      const absenceCollectionIdentifiers = absenceCollection.map(absenceItem => this.getAbsenceIdentifier(absenceItem));
      const absencesToAdd = absences.filter(absenceItem => {
        const absenceIdentifier = this.getAbsenceIdentifier(absenceItem);
        if (absenceCollectionIdentifiers.includes(absenceIdentifier)) {
          return false;
        }
        absenceCollectionIdentifiers.push(absenceIdentifier);
        return true;
      });
      return [...absencesToAdd, ...absenceCollection];
    }
    return absenceCollection;
  }

  protected convertValueFromClient<T extends IAbsence | NewAbsence | PartialUpdateAbsence>(absence: T): RestOf<T> {
    return {
      ...absence,
      dateabsence: absence.dateabsence?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestAbsence): IAbsence {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestAbsence[]): IAbsence[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
