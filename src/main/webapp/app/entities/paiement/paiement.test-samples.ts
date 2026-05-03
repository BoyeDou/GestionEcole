import dayjs from 'dayjs/esm';

import { IPaiement, NewPaiement } from './paiement.model';

export const sampleWithRequiredData: IPaiement = {
  id: 5155,
  montant: 31009.05,
  datepaiement: dayjs('2026-05-03'),
};

export const sampleWithPartialData: IPaiement = {
  id: 3492,
  montant: 11912.39,
  datepaiement: dayjs('2026-05-03'),
};

export const sampleWithFullData: IPaiement = {
  id: 8664,
  montant: 4831.51,
  datepaiement: dayjs('2026-05-03'),
  modepaiement: 'population du Québec',
  libelle: 'premièrement',
};

export const sampleWithNewData: NewPaiement = {
  montant: 30623.7,
  datepaiement: dayjs('2026-05-03'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
