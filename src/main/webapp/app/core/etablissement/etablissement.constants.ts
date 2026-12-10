export const ETABLISSEMENT_STORAGE_KEY = 'douschool.etablissementId';

export interface Etablissement {
  id: number;
  code: string;
  nom: string;
  adresse?: string | null;
  telephone?: string | null;
  email?: string | null;
  logoUrl?: string | null;
  actif: boolean;
}

export type EtablissementPayload = Omit<Etablissement, 'id'> & { id?: number | null };
