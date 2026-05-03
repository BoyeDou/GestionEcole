import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import NoteResolve from './route/note-routing-resolve.service';

const noteRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/note').then(m => m.Note),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/note-detail').then(m => m.NoteDetail),
    resolve: {
      note: NoteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/note-update').then(m => m.NoteUpdate),
    resolve: {
      note: NoteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/note-update').then(m => m.NoteUpdate),
    resolve: {
      note: NoteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default noteRoute;
