import { IInscription } from 'app/entities/inscription/inscription.model';
import { IMatiere } from 'app/entities/matiere/matiere.model';
import { INote } from 'app/entities/note/note.model';

export interface IClasse {
  id: number;
  nomclasse?: string | null;
  niveau?: string | null;
  matiere?: IMatiere | null;
  note?: INote | null;
  inscription?: IInscription | null;
}

export type NewClasse = Omit<IClasse, 'id'> & { id: null };
