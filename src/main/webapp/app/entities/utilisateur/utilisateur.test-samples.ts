import { IUtilisateur, NewUtilisateur } from './utilisateur.model';

export const sampleWithRequiredData: IUtilisateur = {
  id: 7635,
  prenom: 'vaste derechef',
  nom: 'quasiment',
  email: 'Sylvie_Martin42@gmail.com',
  motdepasse: 'payer administration',
};

export const sampleWithPartialData: IUtilisateur = {
  id: 19905,
  prenom: 'moderne au prix de exclure',
  nom: 'police population du Québec',
  email: 'Aveline.Collet@yahoo.fr',
  motdepasse: 'lors de deviner',
};

export const sampleWithFullData: IUtilisateur = {
  id: 18250,
  prenom: 'si bien que concernant',
  nom: 'résister',
  email: 'Pie.Leroux7@yahoo.fr',
  telephone: '+33 170546861',
  motdepasse: 'hors sans que',
};

export const sampleWithNewData: NewUtilisateur = {
  prenom: 'hebdomadaire',
  nom: 'de crainte que calme',
  email: 'Maugis52@hotmail.fr',
  motdepasse: 'outre calme',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
