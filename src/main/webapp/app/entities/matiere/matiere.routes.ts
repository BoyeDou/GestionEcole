import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import MatiereResolve from './route/matiere-routing-resolve.service';

const matiereRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/matiere').then(m => m.Matiere),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/matiere-detail').then(m => m.MatiereDetail),
    resolve: {
      matiere: MatiereResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/matiere-update').then(m => m.MatiereUpdate),
    resolve: {
      matiere: MatiereResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/matiere-update').then(m => m.MatiereUpdate),
    resolve: {
      matiere: MatiereResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default matiereRoute;
