import dayjs from 'dayjs/esm';

import { IEleve } from 'app/entities/eleve/eleve.model';

export interface IPaiement {
  id: number;
  montant?: number | null;
  datepaiement?: dayjs.Dayjs | null;
  modepaiement?: string | null;
  libelle?: string | null;
  facture?: string | null;
  annule?: boolean | null;
  motifAnnulation?: string | null;
  dateAnnulation?: string | null;
  annulePar?: string | null;
  eleve?: IEleve | null;
}

export interface IFacture {
  code: string;
  libelle: string;
  montant: number;
  payee: boolean;
  paiementId?: number | null;
  datepaiement?: string | null;
}

export interface IFacturesEleve {
  eleve: {
    id: number;
    matricule?: string | null;
    prenom?: string | null;
    nom?: string | null;
  };
  factures: IFacture[];
}

export type NewPaiement = Omit<IPaiement, 'id'> & { id: null };
