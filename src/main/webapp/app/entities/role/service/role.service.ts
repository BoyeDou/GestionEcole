import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IRole, NewRole } from '../role.model';

export type PartialUpdateRole = Partial<IRole> & Pick<IRole, 'id'>;

@Injectable()
export class RolesService {
  readonly rolesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly rolesResource = httpResource<IRole[]>(() => {
    const params = this.rolesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of role that have been fetched. It is updated when the rolesResource emits a new value.
   * In case of error while fetching the roles, the signal is set to an empty array.
   */
  readonly roles = computed(() => (this.rolesResource.hasValue() ? this.rolesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/roles');
}

@Injectable({ providedIn: 'root' })
export class RoleService extends RolesService {
  protected readonly http = inject(HttpClient);

  create(role: NewRole): Observable<IRole> {
    return this.http.post<IRole>(this.resourceUrl, role);
  }

  update(role: IRole): Observable<IRole> {
    return this.http.put<IRole>(`${this.resourceUrl}/${encodeURIComponent(this.getRoleIdentifier(role))}`, role);
  }

  partialUpdate(role: PartialUpdateRole): Observable<IRole> {
    return this.http.patch<IRole>(`${this.resourceUrl}/${encodeURIComponent(this.getRoleIdentifier(role))}`, role);
  }

  find(id: number): Observable<IRole> {
    return this.http.get<IRole>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IRole[]>> {
    const options = createRequestOption(req);
    return this.http.get<IRole[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getRoleIdentifier(role: Pick<IRole, 'id'>): number {
    return role.id;
  }

  compareRole(o1: Pick<IRole, 'id'> | null, o2: Pick<IRole, 'id'> | null): boolean {
    return o1 && o2 ? this.getRoleIdentifier(o1) === this.getRoleIdentifier(o2) : o1 === o2;
  }

  addRoleToCollectionIfMissing<Type extends Pick<IRole, 'id'>>(
    roleCollection: Type[],
    ...rolesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const roles: Type[] = rolesToCheck.filter(isPresent);
    if (roles.length > 0) {
      const roleCollectionIdentifiers = roleCollection.map(roleItem => this.getRoleIdentifier(roleItem));
      const rolesToAdd = roles.filter(roleItem => {
        const roleIdentifier = this.getRoleIdentifier(roleItem);
        if (roleCollectionIdentifiers.includes(roleIdentifier)) {
          return false;
        }
        roleCollectionIdentifiers.push(roleIdentifier);
        return true;
      });
      return [...rolesToAdd, ...roleCollection];
    }
    return roleCollection;
  }
}
