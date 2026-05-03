import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'gestionEcoleApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'role',
    data: { pageTitle: 'gestionEcoleApp.role.home.title' },
    loadChildren: () => import('./role/role.routes'),
  },
  {
    path: 'utilisateur',
    data: { pageTitle: 'gestionEcoleApp.utilisateur.home.title' },
    loadChildren: () => import('./utilisateur/utilisateur.routes'),
  },
  {
    path: 'enseignant',
    data: { pageTitle: 'gestionEcoleApp.enseignant.home.title' },
    loadChildren: () => import('./enseignant/enseignant.routes'),
  },
  {
    path: 'matiere',
    data: { pageTitle: 'gestionEcoleApp.matiere.home.title' },
    loadChildren: () => import('./matiere/matiere.routes'),
  },
  {
    path: 'classe',
    data: { pageTitle: 'gestionEcoleApp.classe.home.title' },
    loadChildren: () => import('./classe/classe.routes'),
  },
  {
    path: 'eleve',
    data: { pageTitle: 'gestionEcoleApp.eleve.home.title' },
    loadChildren: () => import('./eleve/eleve.routes'),
  },
  {
    path: 'inscription',
    data: { pageTitle: 'gestionEcoleApp.inscription.home.title' },
    loadChildren: () => import('./inscription/inscription.routes'),
  },
  {
    path: 'note',
    data: { pageTitle: 'gestionEcoleApp.note.home.title' },
    loadChildren: () => import('./note/note.routes'),
  },
  {
    path: 'bulletin',
    data: { pageTitle: 'gestionEcoleApp.bulletin.home.title' },
    loadChildren: () => import('./bulletin/bulletin.routes'),
  },
  {
    path: 'paiement',
    data: { pageTitle: 'gestionEcoleApp.paiement.home.title' },
    loadChildren: () => import('./paiement/paiement.routes'),
  },
  {
    path: 'annee-scolaire',
    data: { pageTitle: 'gestionEcoleApp.anneeScolaire.home.title' },
    loadChildren: () => import('./annee-scolaire/annee-scolaire.routes'),
  },
  {
    path: 'absence',
    data: { pageTitle: 'gestionEcoleApp.absence.home.title' },
    loadChildren: () => import('./absence/absence.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
