import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

const parentRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/parent').then(m => m.Parent),
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/parent-update').then(m => m.ParentUpdate),
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/parent-update').then(m => m.ParentUpdate),
    canActivate: [UserRouteAccessService],
  },
];

export default parentRoute;
