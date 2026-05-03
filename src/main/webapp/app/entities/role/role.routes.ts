import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import RoleResolve from './route/role-routing-resolve.service';

const roleRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/role').then(m => m.Role),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/role-detail').then(m => m.RoleDetail),
    resolve: {
      role: RoleResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/role-update').then(m => m.RoleUpdate),
    resolve: {
      role: RoleResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/role-update').then(m => m.RoleUpdate),
    resolve: {
      role: RoleResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default roleRoute;
