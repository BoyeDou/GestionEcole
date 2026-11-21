import dayjs from 'dayjs/esm';

export interface IEleveParent {
  id: number;
  prenom?: string | null;
  nom?: string | null;
  telephone?: string | null;
}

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
  parent?: IEleveParent | null;
  archive?: boolean | null;
}

export type NewEleve = Omit<IEleve, 'id'> & { id: null };
