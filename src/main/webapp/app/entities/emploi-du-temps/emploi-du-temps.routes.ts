import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

const emploiDuTempsRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./manage/emploi-du-temps'),
    data: {
      pageTitle: 'gestionEcoleApp.emploiDuTemps.home.title',
      authorities: [Authority.ADMIN, Authority.DIRECTION],
    },
    canActivate: [UserRouteAccessService],
  },
];

export default emploiDuTempsRoute;
