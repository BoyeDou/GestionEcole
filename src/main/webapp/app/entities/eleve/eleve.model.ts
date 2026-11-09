import dayjs from 'dayjs/esm';

export interface IEleve {
  id: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  sexe?: string | null;
  datnaiss?: dayjs.Dayjs | null;
  adresse?: string | null;
  userLogin?: string | null;
  parentLogin?: string | null;
}

export type NewEleve = Omit<IEleve, 'id'> & { id: null };
