import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IBulletin, NewBulletin } from '../bulletin.model';

export type PartialUpdateBulletin = Partial<IBulletin> & Pick<IBulletin, 'id'>;

@Injectable()
export class BulletinsService {
  readonly bulletinsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly bulletinsResource = httpResource<IBulletin[]>(() => {
    const params = this.bulletinsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of bulletin that have been fetched. It is updated when the bulletinsResource emits a new value.
   * In case of error while fetching the bulletins, the signal is set to an empty array.
   */
  readonly bulletins = computed(() => (this.bulletinsResource.hasValue() ? this.bulletinsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/bulletins');
}

@Injectable({ providedIn: 'root' })
export class BulletinService extends BulletinsService {
  protected readonly http = inject(HttpClient);

  create(bulletin: NewBulletin): Observable<IBulletin> {
    return this.http.post<IBulletin>(this.resourceUrl, bulletin);
  }

  update(bulletin: IBulletin): Observable<IBulletin> {
    return this.http.put<IBulletin>(`${this.resourceUrl}/${encodeURIComponent(this.getBulletinIdentifier(bulletin))}`, bulletin);
  }

  partialUpdate(bulletin: PartialUpdateBulletin): Observable<IBulletin> {
    return this.http.patch<IBulletin>(`${this.resourceUrl}/${encodeURIComponent(this.getBulletinIdentifier(bulletin))}`, bulletin);
  }

  find(id: number): Observable<IBulletin> {
    return this.http.get<IBulletin>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IBulletin[]>> {
    const options = createRequestOption(req);
    return this.http.get<IBulletin[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getBulletinIdentifier(bulletin: Pick<IBulletin, 'id'>): number {
    return bulletin.id;
  }

  compareBulletin(o1: Pick<IBulletin, 'id'> | null, o2: Pick<IBulletin, 'id'> | null): boolean {
    return o1 && o2 ? this.getBulletinIdentifier(o1) === this.getBulletinIdentifier(o2) : o1 === o2;
  }

  addBulletinToCollectionIfMissing<Type extends Pick<IBulletin, 'id'>>(
    bulletinCollection: Type[],
    ...bulletinsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const bulletins: Type[] = bulletinsToCheck.filter(isPresent);
    if (bulletins.length > 0) {
      const bulletinCollectionIdentifiers = bulletinCollection.map(bulletinItem => this.getBulletinIdentifier(bulletinItem));
      const bulletinsToAdd = bulletins.filter(bulletinItem => {
        const bulletinIdentifier = this.getBulletinIdentifier(bulletinItem);
        if (bulletinCollectionIdentifiers.includes(bulletinIdentifier)) {
          return false;
        }
        bulletinCollectionIdentifiers.push(bulletinIdentifier);
        return true;
      });
      return [...bulletinsToAdd, ...bulletinCollection];
    }
    return bulletinCollection;
  }
}
