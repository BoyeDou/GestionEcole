import { IEleve } from 'app/entities/eleve/eleve.model';

export interface IBulletin {
  id: number;
  semestre?: number | null;
  moyenne?: number | null;
  rang?: number | null;
  appreciation?: string | null;
  eleve?: IEleve | null;
}

export type NewBulletin = Omit<IBulletin, 'id'> & { id: null };
