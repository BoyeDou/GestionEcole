import { IEnseignant } from 'app/entities/enseignant/enseignant.model';

export interface IMatiere {
  id: number;
  nommatiere?: string | null;
  coefficient?: number | null;
  enseignant?: IEnseignant | null;
}

export type NewMatiere = Omit<IMatiere, 'id'> & { id: null };
