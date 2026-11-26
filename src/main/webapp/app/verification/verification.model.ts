export interface IVerification {
  type: string;
  valide: boolean;
  statut: string;
  nom: string;
  matricule?: string | null;
  libelle?: string | null;
  montant?: number | null;
  date?: string | null;
  semestre?: number | null;
  moyenne?: number | null;
  message?: string | null;
  verifieLe?: string | null;
}
