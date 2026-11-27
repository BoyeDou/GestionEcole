import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

import { errorRoute } from './layouts/error/error.route';

const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./home/home'),
    title: 'home.title',
  },
  {
    path: '',
    loadComponent: () => import('./layouts/navbar/navbar'),
    outlet: 'navbar',
  },
  {
    path: 'admin',
    data: {
      authorities: [Authority.ADMIN],
    },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/admin.routes'),
  },
  {
    path: 'account',
    loadChildren: () => import('./account/account.route'),
  },
  {
    path: 'login',
    loadComponent: () => import('./login/login'),
    title: 'login.title',
  },
  {
    path: 'mon-espace',
    loadComponent: () => import('./mon-espace/mon-espace'),
    title: 'monEspace.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION, Authority.PROFESSEUR, Authority.ELEVE, Authority.PARENT],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'messagerie',
    loadComponent: () => import('./messagerie/messagerie'),
    title: 'messagerie.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION, Authority.PROFESSEUR, Authority.ELEVE, Authority.PARENT],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'annonces',
    loadComponent: () => import('./annonces/annonces'),
    title: 'annonces.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION, Authority.PROFESSEUR, Authority.ELEVE, Authority.PARENT],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'pilotage',
    loadComponent: () => import('./pilotage/pilotage'),
    title: 'pilotage.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'recherche',
    loadComponent: () => import('./search/search'),
    title: 'search.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'audit',
    loadComponent: () => import('./entities/audit/list/audit'),
    title: 'audit.title',
    data: {
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'verifier/:token',
    loadComponent: () => import('./verification/verification'),
    title: 'verification.title',
  },
  {
    path: '',
    loadChildren: () => import('./entities/entity.routes'),
  },
  ...errorRoute,
];

export default routes;
