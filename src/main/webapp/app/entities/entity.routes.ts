import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { Authority } from 'app/shared/jhipster/constants';

const adminOnly = {
  authorities: [Authority.ADMIN],
};

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'gestionEcoleApp.adminAuthority.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'role',
    data: { pageTitle: 'gestionEcoleApp.role.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./role/role.routes'),
  },
  {
    path: 'utilisateur',
    data: { pageTitle: 'gestionEcoleApp.utilisateur.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./utilisateur/utilisateur.routes'),
  },
  {
    path: 'enseignant',
    data: { pageTitle: 'gestionEcoleApp.enseignant.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./enseignant/enseignant.routes'),
  },
  {
    path: 'matiere',
    data: { pageTitle: 'gestionEcoleApp.matiere.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./matiere/matiere.routes'),
  },
  {
    path: 'classe',
    data: { pageTitle: 'gestionEcoleApp.classe.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./classe/classe.routes'),
  },
  {
    path: 'eleve',
    data: { pageTitle: 'gestionEcoleApp.eleve.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./eleve/eleve.routes'),
  },
  {
    path: 'inscription',
    data: { pageTitle: 'gestionEcoleApp.inscription.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./inscription/inscription.routes'),
  },
  {
    path: 'note',
    data: { pageTitle: 'gestionEcoleApp.note.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./note/note.routes'),
  },
  {
    path: 'bulletin',
    data: { pageTitle: 'gestionEcoleApp.bulletin.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./bulletin/bulletin.routes'),
  },
  {
    path: 'paiement',
    data: { pageTitle: 'gestionEcoleApp.paiement.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./paiement/paiement.routes'),
  },
  {
    path: 'annee-scolaire',
    data: { pageTitle: 'gestionEcoleApp.anneeScolaire.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./annee-scolaire/annee-scolaire.routes'),
  },
  {
    path: 'absence',
    data: { pageTitle: 'gestionEcoleApp.absence.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./absence/absence.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title', ...adminOnly },
    canActivate: [UserRouteAccessService],
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
