import dayjs from 'dayjs/esm';

export interface IEnseignant {
  id: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  datnaiss?: dayjs.Dayjs | null;
  cin?: string | null;
  specialite?: string | null;
  userLogin?: string | null;
}

export type NewEnseignant = Omit<IEnseignant, 'id'> & { id: null };
