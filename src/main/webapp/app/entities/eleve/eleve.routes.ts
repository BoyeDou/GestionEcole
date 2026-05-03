import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EleveResolve from './route/eleve-routing-resolve.service';

const eleveRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/eleve').then(m => m.Eleve),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/eleve-detail').then(m => m.EleveDetail),
    resolve: {
      eleve: EleveResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/eleve-update').then(m => m.EleveUpdate),
    resolve: {
      eleve: EleveResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/eleve-update').then(m => m.EleveUpdate),
    resolve: {
      eleve: EleveResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default eleveRoute;
