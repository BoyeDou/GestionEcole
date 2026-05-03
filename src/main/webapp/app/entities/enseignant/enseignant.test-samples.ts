import { IEnseignant, NewEnseignant } from './enseignant.model';

export const sampleWithRequiredData: IEnseignant = {
  id: 14621,
};

export const sampleWithPartialData: IEnseignant = {
  id: 14920,
  grade: 'tellement',
};

export const sampleWithFullData: IEnseignant = {
  id: 22784,
  specialite: 'délégation',
  grade: 'via rudement',
};

export const sampleWithNewData: NewEnseignant = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
