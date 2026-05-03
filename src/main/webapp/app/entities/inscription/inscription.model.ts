import dayjs from 'dayjs/esm';

import { IEleve } from 'app/entities/eleve/eleve.model';

export interface IInscription {
  id: number;
  dateinscription?: dayjs.Dayjs | null;
  eleve?: IEleve | null;
}

export type NewInscription = Omit<IInscription, 'id'> & { id: null };
