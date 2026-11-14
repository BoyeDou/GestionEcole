import dayjs from 'dayjs/esm';

import { IInscription, NewInscription } from './inscription.model';

export const sampleWithRequiredData: IInscription = {
  id: 8882,
  dateinscription: dayjs('2026-05-03'),
  anneeScolaire: '2025-2026',
};

export const sampleWithPartialData: IInscription = {
  id: 4369,
  dateinscription: dayjs('2026-05-02'),
  anneeScolaire: '2025-2026',
};

export const sampleWithFullData: IInscription = {
  id: 25479,
  dateinscription: dayjs('2026-05-03'),
  anneeScolaire: '2025-2026',
};

export const sampleWithNewData: NewInscription = {
  dateinscription: dayjs('2026-05-03'),
  anneeScolaire: '2025-2026',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
