import dayjs from 'dayjs/esm';

import { IEleve } from 'app/entities/eleve/eleve.model';

export interface INote {
  id: number;
  valeur?: number | null;
  typenote?: string | null;
  datenote?: dayjs.Dayjs | null;
  semestre?: number | null;
  eleve?: IEleve | null;
}

export type NewNote = Omit<INote, 'id'> & { id: null };
