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
  matiereId?: number | null;
  matiere?: string | null;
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

export interface AbsenceInfo {
  id: number;
  eleveId?: number | null;
  matricule?: string | null;
  eleve?: string | null;
  dateabsence?: string | null;
  motif?: string | null;
  nbrheures?: number | null;
  justifiee?: boolean;
  motifJustification?: string | null;
  dateJustification?: string | null;
  justifieePar?: string | null;
}

export interface PaiementEleve {
  eleve: EleveInfo;
  paiements: PaiementInfo[];
  total: number;
}

export interface BulletinMatiere {
  matiereId: number;
  nommatiere?: string | null;
  coefficient?: number | null;
  moyenneDevoir?: number | null;
  moyenneComposition?: number | null;
  moyenne?: number | null;
  nombreDevoirs?: number | null;
}

export interface BulletinSemestre {
  semestre: number;
  notes: NoteInfo[];
  moyenne?: number | null;
  appreciation?: string | null;
  matieres: BulletinMatiere[];
}

export interface BulletinInfo {
  eleve: EleveInfo;
  semestres: BulletinSemestre[];
  moyenne?: number | null;
  nombreNotes: number;
  rang?: number | null;
  nombreAbsences?: number | null;
}

export interface PublicationSemestre {
  semestre: number;
  publie: boolean;
  datePublication?: string | null;
}

export interface NotificationInfo {
  id: number;
  titre: string;
  message?: string | null;
  type?: string | null;
  dateCreation?: string | null;
  lue: boolean;
  lien?: string | null;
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
  absences: AbsenceInfo[];
  classesDetail: ClasseDetail[];
  paiementsParEleve: PaiementEleve[];
  bulletins: BulletinInfo[];
  totalEleves?: number | null;
  totalEnseignants?: number | null;
  totalClasses?: number | null;
  totalNotes?: number | null;
  totalPaiements?: number | null;
  publications: PublicationSemestre[];
}

export interface NoteRequest {
  id?: number | null;
  eleveId: number;
  valeur: number;
  typenote?: string;
  datenote?: string;
  semestre?: number;
  matiereId?: number | null;
}
