import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

import BulletinResolve from './route/bulletin-routing-resolve.service';

const bulletinRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/bulletin').then(m => m.Bulletin),
    data: {
      defaultSort: `id,${ASC}`,
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/bulletin-detail').then(m => m.BulletinDetail),
    resolve: {
      bulletin: BulletinResolve,
    },
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/bulletin-update').then(m => m.BulletinUpdate),
    resolve: {
      bulletin: BulletinResolve,
    },
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
];

export default bulletinRoute;
