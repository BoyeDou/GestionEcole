import { IUtilisateur } from 'app/entities/utilisateur/utilisateur.model';

export interface IEnseignant {
  id: number;
  specialite?: string | null;
  grade?: string | null;
  utilisateur?: IUtilisateur | null;
}

export type NewEnseignant = Omit<IEnseignant, 'id'> & { id: null };
