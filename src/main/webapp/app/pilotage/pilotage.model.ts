export interface ClasseEffectif {
  id: number;
  nom: string;
  effectif: number;
}

export interface PaiementRecent {
  id: number;
  eleve: string;
  matricule?: string | null;
  montant: number;
  datepaiement?: string | null;
  libelle?: string | null;
  annule: boolean;
}

export interface RecetteMois {
  mois: string;
  libelle: string;
  montant: number;
}

export interface AbsenceClasse {
  id: number;
  nom: string;
  nombre: number;
}

export interface PilotageData {
  effectif: number;
  enseignants: number;
  classes: number;
  recettesEncaissees: number;
  recettesAnnulees: number;
  impayes: number;
  tauxRecouvrement: number;
  paiementsMois: number;
  absencesMois: number;
  moyenneGenerale?: number | null;
  effectifsParClasse: ClasseEffectif[];
  derniersPaiements: PaiementRecent[];
  recettesParMois: RecetteMois[];
  absencesParClasse: AbsenceClasse[];
}
