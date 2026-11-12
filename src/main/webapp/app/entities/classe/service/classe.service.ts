import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ClasseFormValue, ClasseMatierePayload, IClasse } from '../classe.model';

export type PartialUpdateClasse = Partial<ClasseFormValue> & Pick<IClasse, 'id'>;

@Injectable()
export class ClassesService {
  readonly classesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly classesResource = httpResource<IClasse[]>(() => {
    const params = this.classesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of classe that have been fetched. It is updated when the classesResource emits a new value.
   * In case of error while fetching the classes, the signal is set to an empty array.
   */
  readonly classes = computed(() => (this.classesResource.hasValue() ? this.classesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/classes');
}

@Injectable({ providedIn: 'root' })
export class ClasseService extends ClassesService {
  protected readonly http = inject(HttpClient);

  create(classe: ClasseFormValue): Observable<IClasse> {
    return this.http.post<IClasse>(this.resourceUrl, this.payload(classe));
  }

  update(classe: ClasseFormValue & { id: number }): Observable<IClasse> {
    return this.http.put<IClasse>(`${this.resourceUrl}/${encodeURIComponent(classe.id)}`, this.payload(classe));
  }

  partialUpdate(classe: PartialUpdateClasse): Observable<IClasse> {
    return this.http.patch<IClasse>(`${this.resourceUrl}/${encodeURIComponent(this.getClasseIdentifier(classe))}`, this.payload(classe));
  }

  find(id: number): Observable<IClasse> {
    return this.http.get<IClasse>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IClasse[]>> {
    const options = createRequestOption(req);
    return this.http.get<IClasse[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getClasseIdentifier(classe: Pick<IClasse, 'id'>): number {
    return classe.id;
  }

  compareClasse(o1: Pick<IClasse, 'id'> | null, o2: Pick<IClasse, 'id'> | null): boolean {
    return o1 && o2 ? this.getClasseIdentifier(o1) === this.getClasseIdentifier(o2) : o1 === o2;
  }

  addClasseToCollectionIfMissing<Type extends Pick<IClasse, 'id'>>(
    classeCollection: Type[],
    ...classesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const classes: Type[] = classesToCheck.filter(isPresent);
    if (classes.length > 0) {
      const classeCollectionIdentifiers = classeCollection.map(classeItem => this.getClasseIdentifier(classeItem));
      const classesToAdd = classes.filter(classeItem => {
        const classeIdentifier = this.getClasseIdentifier(classeItem);
        if (classeCollectionIdentifiers.includes(classeIdentifier)) {
          return false;
        }
        classeCollectionIdentifiers.push(classeIdentifier);
        return true;
      });
      return [...classesToAdd, ...classeCollection];
    }
    return classeCollection;
  }

  private payload(classe: Partial<ClasseFormValue>): { nomclasse?: string | null; matieres?: ClasseMatierePayload[] } {
    return {
      nomclasse: classe.nomclasse,
      matieres: classe.matieres ?? [],
    };
  }
}
