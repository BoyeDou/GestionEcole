export interface EmploiDuTempsMatiere {
  id: number;
  nommatiere?: string | null;
  coefficient?: number | null;
}

export interface EmploiDuTempsClasse {
  id: number;
  nomclasse?: string | null;
}

export interface EmploiDuTempsEnseignant {
  id: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  specialite?: string | null;
}

export interface EmploiDuTemps {
  id: number;
  jour?: string | null;
  heureDebut?: string | null;
  heureFin?: string | null;
  salle?: string | null;
  matiere?: EmploiDuTempsMatiere | null;
  classe?: EmploiDuTempsClasse | null;
  enseignant?: EmploiDuTempsEnseignant | null;
}

export interface ClasseMatiereOption {
  id: number;
  nommatiere?: string | null;
  coefficient?: number | null;
  enseignantId?: number | null;
  enseignantNom?: string | null;
}

export interface ClasseOption {
  id: number;
  nomclasse?: string | null;
  matieres: ClasseMatiereOption[];
  effectif?: number | null;
}

export interface EmploiDuTempsRequest {
  jour: string;
  heureDebut: string;
  heureFin: string;
  salle?: string | null;
  matiereId: number;
  classeId: number;
  enseignantId?: number | null;
}

export interface Creneau {
  debut: string;
  fin: string;
  label: string;
}
