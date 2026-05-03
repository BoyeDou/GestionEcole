import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EnseignantResolve from './route/enseignant-routing-resolve.service';

const enseignantRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/enseignant').then(m => m.Enseignant),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/enseignant-detail').then(m => m.EnseignantDetail),
    resolve: {
      enseignant: EnseignantResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/enseignant-update').then(m => m.EnseignantUpdate),
    resolve: {
      enseignant: EnseignantResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/enseignant-update').then(m => m.EnseignantUpdate),
    resolve: {
      enseignant: EnseignantResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default enseignantRoute;
