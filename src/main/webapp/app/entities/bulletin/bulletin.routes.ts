import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import BulletinResolve from './route/bulletin-routing-resolve.service';

const bulletinRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/bulletin').then(m => m.Bulletin),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/bulletin-detail').then(m => m.BulletinDetail),
    resolve: {
      bulletin: BulletinResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/bulletin-update').then(m => m.BulletinUpdate),
    resolve: {
      bulletin: BulletinResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/bulletin-update').then(m => m.BulletinUpdate),
    resolve: {
      bulletin: BulletinResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default bulletinRoute;
