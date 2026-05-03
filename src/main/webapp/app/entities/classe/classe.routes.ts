import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ClasseResolve from './route/classe-routing-resolve.service';

const classeRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/classe').then(m => m.Classe),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/classe-detail').then(m => m.ClasseDetail),
    resolve: {
      classe: ClasseResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/classe-update').then(m => m.ClasseUpdate),
    resolve: {
      classe: ClasseResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/classe-update').then(m => m.ClasseUpdate),
    resolve: {
      classe: ClasseResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default classeRoute;
