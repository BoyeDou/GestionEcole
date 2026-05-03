import dayjs from 'dayjs/esm';

import { IEleve } from 'app/entities/eleve/eleve.model';

export interface IPaiement {
  id: number;
  montant?: number | null;
  datepaiement?: dayjs.Dayjs | null;
  modepaiement?: string | null;
  libelle?: string | null;
  eleve?: IEleve | null;
}

export type NewPaiement = Omit<IPaiement, 'id'> & { id: null };
