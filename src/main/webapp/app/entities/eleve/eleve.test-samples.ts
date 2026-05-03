import dayjs from 'dayjs/esm';

import { IEleve, NewEleve } from './eleve.model';

export const sampleWithRequiredData: IEleve = {
  id: 4137,
  matricule: 'malade',
};

export const sampleWithPartialData: IEleve = {
  id: 2298,
  matricule: 'fonctionner',
  datnaiss: dayjs('2026-05-03'),
};

export const sampleWithFullData: IEleve = {
  id: 21289,
  matricule: 'équipe de recherche',
  sexe: 'afin de ouin de façon à ce que',
  datnaiss: dayjs('2026-05-03'),
  adresse: 'de façon que',
};

export const sampleWithNewData: NewEleve = {
  matricule: 'tchou tchouu',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
