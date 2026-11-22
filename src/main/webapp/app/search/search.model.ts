export interface SearchItem {
  type: string;
  id: number;
  libelle: string;
  detail?: string | null;
  lien: string;
}

export interface SearchResponse {
  resultats: SearchItem[];
}
