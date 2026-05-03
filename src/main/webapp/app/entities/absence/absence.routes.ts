import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AbsenceResolve from './route/absence-routing-resolve.service';

const absenceRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/absence').then(m => m.Absence),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/absence-detail').then(m => m.AbsenceDetail),
    resolve: {
      absence: AbsenceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/absence-update').then(m => m.AbsenceUpdate),
    resolve: {
      absence: AbsenceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/absence-update').then(m => m.AbsenceUpdate),
    resolve: {
      absence: AbsenceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default absenceRoute;
