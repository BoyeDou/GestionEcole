export interface IRole {
  id: number;
  nomrole?: string | null;
}

export type NewRole = Omit<IRole, 'id'> & { id: null };
