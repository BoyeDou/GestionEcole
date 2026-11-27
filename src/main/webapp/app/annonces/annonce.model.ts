export interface IAnnonceClasse {
  id: number;
  nom?: string | null;
}

export interface IAnnonce {
  id: number;
  titre: string;
  contenu: string;
  auteurLogin: string;
  dateCreation: string;
  dateExpiration?: string | null;
  epinglee: boolean;
  archive: boolean;
  roles: string[];
  classes: IAnnonceClasse[];
}

export interface IAnnonceRequest {
  titre: string;
  contenu: string;
  roles: string[];
  classeIds: number[];
  dateExpiration?: string | null;
  epinglee: boolean;
}
