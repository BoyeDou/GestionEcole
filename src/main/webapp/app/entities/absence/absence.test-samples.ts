import dayjs from 'dayjs/esm';

import { IAbsence, NewAbsence } from './absence.model';

export const sampleWithRequiredData: IAbsence = {
  id: 9640,
  dateabsence: dayjs('2026-05-03'),
};

export const sampleWithPartialData: IAbsence = {
  id: 32736,
  dateabsence: dayjs('2026-05-02'),
  motif: 'tousser membre à vie ha ha',
};

export const sampleWithFullData: IAbsence = {
  id: 8086,
  dateabsence: dayjs('2026-05-03'),
  motif: 'suggérer',
  nbrheures: 32720,
};

export const sampleWithNewData: NewAbsence = {
  dateabsence: dayjs('2026-05-03'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
