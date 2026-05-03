import { IMatiere, NewMatiere } from './matiere.model';

export const sampleWithRequiredData: IMatiere = {
  id: 19021,
  nommatiere: 'quand de façon que',
};

export const sampleWithPartialData: IMatiere = {
  id: 1046,
  nommatiere: 'en dehors de cuicui de peur que',
};

export const sampleWithFullData: IMatiere = {
  id: 1103,
  nommatiere: 'pisser absolument corps enseignant',
  coefficient: 6889,
};

export const sampleWithNewData: NewMatiere = {
  nommatiere: 'dans la mesure où ébranler',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
