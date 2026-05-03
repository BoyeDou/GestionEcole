import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IUtilisateur, NewUtilisateur } from '../utilisateur.model';

export type PartialUpdateUtilisateur = Partial<IUtilisateur> & Pick<IUtilisateur, 'id'>;

@Injectable()
export class UtilisateursService {
  readonly utilisateursParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly utilisateursResource = httpResource<IUtilisateur[]>(() => {
    const params = this.utilisateursParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of utilisateur that have been fetched. It is updated when the utilisateursResource emits a new value.
   * In case of error while fetching the utilisateurs, the signal is set to an empty array.
   */
  readonly utilisateurs = computed(() => (this.utilisateursResource.hasValue() ? this.utilisateursResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/utilisateurs');
}

@Injectable({ providedIn: 'root' })
export class UtilisateurService extends UtilisateursService {
  protected readonly http = inject(HttpClient);

  create(utilisateur: NewUtilisateur): Observable<IUtilisateur> {
    return this.http.post<IUtilisateur>(this.resourceUrl, utilisateur);
  }

  update(utilisateur: IUtilisateur): Observable<IUtilisateur> {
    return this.http.put<IUtilisateur>(
      `${this.resourceUrl}/${encodeURIComponent(this.getUtilisateurIdentifier(utilisateur))}`,
      utilisateur,
    );
  }

  partialUpdate(utilisateur: PartialUpdateUtilisateur): Observable<IUtilisateur> {
    return this.http.patch<IUtilisateur>(
      `${this.resourceUrl}/${encodeURIComponent(this.getUtilisateurIdentifier(utilisateur))}`,
      utilisateur,
    );
  }

  find(id: number): Observable<IUtilisateur> {
    return this.http.get<IUtilisateur>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IUtilisateur[]>> {
    const options = createRequestOption(req);
    return this.http.get<IUtilisateur[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getUtilisateurIdentifier(utilisateur: Pick<IUtilisateur, 'id'>): number {
    return utilisateur.id;
  }

  compareUtilisateur(o1: Pick<IUtilisateur, 'id'> | null, o2: Pick<IUtilisateur, 'id'> | null): boolean {
    return o1 && o2 ? this.getUtilisateurIdentifier(o1) === this.getUtilisateurIdentifier(o2) : o1 === o2;
  }

  addUtilisateurToCollectionIfMissing<Type extends Pick<IUtilisateur, 'id'>>(
    utilisateurCollection: Type[],
    ...utilisateursToCheck: (Type | null | undefined)[]
  ): Type[] {
    const utilisateurs: Type[] = utilisateursToCheck.filter(isPresent);
    if (utilisateurs.length > 0) {
      const utilisateurCollectionIdentifiers = utilisateurCollection.map(utilisateurItem => this.getUtilisateurIdentifier(utilisateurItem));
      const utilisateursToAdd = utilisateurs.filter(utilisateurItem => {
        const utilisateurIdentifier = this.getUtilisateurIdentifier(utilisateurItem);
        if (utilisateurCollectionIdentifiers.includes(utilisateurIdentifier)) {
          return false;
        }
        utilisateurCollectionIdentifiers.push(utilisateurIdentifier);
        return true;
      });
      return [...utilisateursToAdd, ...utilisateurCollection];
    }
    return utilisateurCollection;
  }
}
