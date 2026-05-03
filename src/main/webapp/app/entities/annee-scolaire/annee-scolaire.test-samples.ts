import dayjs from 'dayjs/esm';

import { IAnneeScolaire, NewAnneeScolaire } from './annee-scolaire.model';

export const sampleWithRequiredData: IAnneeScolaire = {
  id: 13307,
  datedebut: dayjs('2026-05-03'),
  datefin: dayjs('2026-05-03'),
};

export const sampleWithPartialData: IAnneeScolaire = {
  id: 5037,
  datedebut: dayjs('2026-05-03'),
  datefin: dayjs('2026-05-03'),
  libelle: 'terriblement au-dedans de fade',
};

export const sampleWithFullData: IAnneeScolaire = {
  id: 3799,
  datedebut: dayjs('2026-05-03'),
  datefin: dayjs('2026-05-03'),
  libelle: 'à condition que beaucoup',
};

export const sampleWithNewData: NewAnneeScolaire = {
  datedebut: dayjs('2026-05-03'),
  datefin: dayjs('2026-05-02'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
