export const ETABLISSEMENT_STORAGE_KEY = 'douschool.etablissementId';

export interface Etablissement {
  id: number;
  code: string;
  nom: string;
  logoUrl?: string | null;
  actif: boolean;
}
