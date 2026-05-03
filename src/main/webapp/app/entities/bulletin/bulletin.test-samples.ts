import { IBulletin, NewBulletin } from './bulletin.model';

export const sampleWithRequiredData: IBulletin = {
  id: 7405,
};

export const sampleWithPartialData: IBulletin = {
  id: 24356,
  moyenne: 20200.59,
};

export const sampleWithFullData: IBulletin = {
  id: 20672,
  semestre: 26686,
  moyenne: 9393.86,
  rang: 23340,
  appreciation: 'quitte à au-dehors au-dessous de',
};

export const sampleWithNewData: NewBulletin = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
