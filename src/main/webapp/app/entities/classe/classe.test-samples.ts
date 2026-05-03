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
  niveau: 'rectorat réjouir',
};

export const sampleWithNewData: NewClasse = {
  nomclasse: 'd’autant que',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
