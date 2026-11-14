export interface IParent {
  id: number;
  prenom?: string | null;
  nom?: string | null;
  telephone?: string | null;
  userLogin?: string | null;
  nombreEnfants?: number | null;
}

export type NewParent = Omit<IParent, 'id'> & { id: null };
