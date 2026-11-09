import { IClasse, NewClasse } from './classe.model';

export const sampleWithRequiredData: IClasse = {
  id: 27400,
  nomclasse: 'sympathique',
};

export const sampleWithPartialData: IClasse = {
  id: 10525,
  nomclasse: 'pendant que',
};

export const sampleWithFullData: IClasse = {
  id: 2624,
  nomclasse: 'déplacer',
  matieres: [{ id: 30656, nommatiere: 'Mathématiques', coefficient: 4 }],
  eleves: [{ id: 32765, matricule: 'EDS121292', prenom: 'Doudou', nom: 'Sene' }],
  effectif: 1,
};

export const sampleWithNewData: NewClasse = {
  nomclasse: 'd’autant que',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
