export interface IClasseMatiere {
  id?: number;
  nommatiere?: string | null;
  coefficient?: number | null;
  enseignantId?: number | null;
  enseignantNom?: string | null;
}

export interface IClasseEleve {
  id?: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  sexe?: string | null;
  datnaiss?: string | null;
}

export interface IClasse {
  id: number;
  nomclasse?: string | null;
  matieres?: IClasseMatiere[];
  eleves?: IClasseEleve[];
  effectif?: number | null;
}

export interface ClasseMatierePayload {
  matiereId: number;
  enseignantId: number | null;
}

export interface ClassePayload {
  nomclasse?: string | null;
  matieres?: ClasseMatierePayload[];
}

export type ClasseFormValue = ClassePayload & { id: number | null };

export type NewClasse = ClassePayload & { id: null };
