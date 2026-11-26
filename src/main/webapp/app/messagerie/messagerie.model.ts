export interface IParticipant {
  login: string;
  nom: string;
}

export interface IMessage {
  id: number;
  conversationId: number;
  expediteurLogin: string;
  expediteurNom: string;
  contenu: string;
  dateEnvoi?: string | null;
}

export interface IConversation {
  id: number;
  type: 'DIRECT' | 'GROUP' | string;
  nom: string;
  participants: IParticipant[];
  lastMessage?: string | null;
  lastDate?: string | null;
  unreadCount: number;
}

export interface IRecipient {
  login: string;
  nom: string;
  role?: string | null;
}

export interface IContact {
  id: number;
  login: string;
  nom: string;
  statut: string;
  dateDemande?: string | null;
}
