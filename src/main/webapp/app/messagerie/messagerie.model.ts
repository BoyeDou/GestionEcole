export interface IMessage {
  id: number;
  expediteurLogin: string;
  destinataireLogin: string;
  contenu: string;
  dateEnvoi?: string | null;
  lu: boolean;
}

export interface IConversation {
  otherLogin: string;
  otherName: string;
  lastMessage: string;
  lastDate?: string | null;
  unreadCount: number;
}

export interface IRecipient {
  login: string;
  nom: string;
  authorities: string[];
}
