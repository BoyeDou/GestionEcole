import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AnneeScolaireResolve from './route/annee-scolaire-routing-resolve.service';

const anneeScolaireRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/annee-scolaire').then(m => m.AnneeScolaire),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/annee-scolaire-detail').then(m => m.AnneeScolaireDetail),
    resolve: {
      anneeScolaire: AnneeScolaireResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/annee-scolaire-update').then(m => m.AnneeScolaireUpdate),
    resolve: {
      anneeScolaire: AnneeScolaireResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/annee-scolaire-update').then(m => m.AnneeScolaireUpdate),
    resolve: {
      anneeScolaire: AnneeScolaireResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default anneeScolaireRoute;
