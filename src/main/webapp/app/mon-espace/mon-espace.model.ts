export interface EleveInfo {
  id: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  sexe?: string | null;
  datnaiss?: string | null;
  adresse?: string | null;
}

export interface EnseignantInfo {
  id: number;
  matricule?: string | null;
  prenom?: string | null;
  nom?: string | null;
  specialite?: string | null;
  cin?: string | null;
  datnaiss?: string | null;
}

export interface MatiereInfo {
  id: number;
  nommatiere?: string | null;
  coefficient?: number | null;
  enseignant?: string | null;
}

export interface ClasseInfo {
  id: number;
  nomclasse?: string | null;
  effectif?: number | null;
}

export interface NoteInfo {
  id: number;
  valeur?: number | null;
  typenote?: string | null;
  datenote?: string | null;
  semestre?: number | null;
  eleveId?: number | null;
  matricule?: string | null;
}

export interface PaiementInfo {
  id: number;
  montant?: number | null;
  datepaiement?: string | null;
  modepaiement?: string | null;
  libelle?: string | null;
  eleveId?: number | null;
  matricule?: string | null;
}

export interface CoursInfo {
  id: number;
  jour?: string | null;
  heureDebut?: string | null;
  heureFin?: string | null;
  salle?: string | null;
  matiere?: string | null;
  classe?: string | null;
  enseignant?: string | null;
}

export interface ClasseDetail {
  id: number;
  nomclasse?: string | null;
  matieres: MatiereInfo[];
  eleves: EleveInfo[];
  effectif?: number | null;
  cours: CoursInfo[];
}

export interface PaiementEleve {
  eleve: EleveInfo;
  paiements: PaiementInfo[];
  total: number;
}

export interface BulletinSemestre {
  semestre: number;
  notes: NoteInfo[];
  moyenne?: number | null;
  appreciation?: string | null;
}

export interface BulletinInfo {
  eleve: EleveInfo;
  semestres: BulletinSemestre[];
  moyenne?: number | null;
  nombreNotes: number;
}

export interface MonEspace {
  login: string;
  roles: string[];
  eleve?: EleveInfo | null;
  enfants: EleveInfo[];
  enseignant?: EnseignantInfo | null;
  classes: ClasseInfo[];
  eleves: EleveInfo[];
  notes: NoteInfo[];
  paiements: PaiementInfo[];
  emploiDuTemps: CoursInfo[];
  classesDetail: ClasseDetail[];
  paiementsParEleve: PaiementEleve[];
  bulletins: BulletinInfo[];
  totalEleves?: number | null;
  totalEnseignants?: number | null;
  totalClasses?: number | null;
  totalNotes?: number | null;
  totalPaiements?: number | null;
}

export interface NoteRequest {
  eleveId: number;
  valeur: number;
  typenote?: string;
  datenote?: string;
  semestre?: number;
}
