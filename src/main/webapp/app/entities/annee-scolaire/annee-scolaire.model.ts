import dayjs from 'dayjs/esm';

import { IAbsence } from 'app/entities/absence/absence.model';
import { IBulletin } from 'app/entities/bulletin/bulletin.model';
import { IPaiement } from 'app/entities/paiement/paiement.model';

export interface IAnneeScolaire {
  id: number;
  datedebut?: dayjs.Dayjs | null;
  datefin?: dayjs.Dayjs | null;
  libelle?: string | null;
  bulletin?: IBulletin | null;
  paiement?: IPaiement | null;
  absence?: IAbsence | null;
}

export type NewAnneeScolaire = Omit<IAnneeScolaire, 'id'> & { id: null };
