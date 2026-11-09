import dayjs from 'dayjs/esm';

import { IEnseignant, NewEnseignant } from './enseignant.model';

export const sampleWithRequiredData: IEnseignant = {
  id: 14621,
  prenom: 'Awa',
  nom: 'Diop',
  datnaiss: dayjs('1985-04-10'),
};

export const sampleWithPartialData: IEnseignant = {
  id: 14920,
  prenom: 'Jean',
  nom: 'Dupont',
  datnaiss: dayjs('1983-09-02'),
  specialite: 'Français',
};

export const sampleWithFullData: IEnseignant = {
  id: 22784,
  matricule: 'PAD100485',
  prenom: 'Awa',
  nom: 'Diop',
  datnaiss: dayjs('1985-04-10'),
  cin: 'CIN-001',
  specialite: 'Mathématiques',
};

export const sampleWithNewData: NewEnseignant = {
  id: null,
  prenom: 'Awa',
  nom: 'Diop',
  datnaiss: dayjs('1985-04-10'),
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
