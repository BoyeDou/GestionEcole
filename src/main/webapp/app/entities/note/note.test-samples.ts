import dayjs from 'dayjs/esm';

import { INote, NewNote } from './note.model';

export const sampleWithRequiredData: INote = {
  id: 24031,
  valeur: 19916.64,
};

export const sampleWithPartialData: INote = {
  id: 25734,
  valeur: 22191.03,
  typenote: 'interpréter achever',
};

export const sampleWithFullData: INote = {
  id: 16663,
  valeur: 31216.14,
  typenote: 'premièrement',
  datenote: dayjs('2026-05-02'),
  semestre: 31688,
};

export const sampleWithNewData: NewNote = {
  valeur: 17743.55,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
