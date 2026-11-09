import dayjs from 'dayjs/esm';

import { IEleve, NewEleve } from './eleve.model';

export const sampleWithRequiredData: IEleve = {
  id: 4137,
  matricule: 'EDS121292',
  prenom: 'Doudou',
  nom: 'Sene',
  datnaiss: dayjs('1992-12-12'),
};

export const sampleWithPartialData: IEleve = {
  id: 2298,
  matricule: 'EAD050395',
  prenom: 'Awa',
  nom: 'Diop',
  datnaiss: dayjs('1995-03-05'),
};

export const sampleWithFullData: IEleve = {
  id: 21289,
  matricule: 'EMS210794',
  prenom: 'Moussa',
  nom: 'Sarr',
  sexe: 'M',
  datnaiss: dayjs('1994-07-21'),
  adresse: 'Douala, Cameroun',
};

export const sampleWithNewData: NewEleve = {
  id: null,
  prenom: 'Doudou',
  nom: 'Sene',
  datnaiss: dayjs('1992-12-12'),
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
