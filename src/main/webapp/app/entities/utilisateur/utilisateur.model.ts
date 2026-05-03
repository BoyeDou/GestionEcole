import { IRole } from 'app/entities/role/role.model';

export interface IUtilisateur {
  id: number;
  prenom?: string | null;
  nom?: string | null;
  email?: string | null;
  telephone?: string | null;
  motdepasse?: string | null;
  role?: IRole | null;
}

export type NewUtilisateur = Omit<IUtilisateur, 'id'> & { id: null };
