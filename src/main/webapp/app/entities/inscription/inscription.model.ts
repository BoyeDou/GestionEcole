import dayjs from 'dayjs/esm';

import { IClasse } from 'app/entities/classe/classe.model';
import { IEleve } from 'app/entities/eleve/eleve.model';

export interface IInscription {
  id: number;
  dateinscription?: dayjs.Dayjs | null;
  anneeScolaire?: string | null;
  classe?: IClasse | null;
  eleve?: IEleve | null;
}

export type NewInscription = Omit<IInscription, 'id'> & { id: null };
