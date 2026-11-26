import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Subscription } from 'rxjs';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

import { IMessagingEvent, MessagerieRealtimeService } from './messagerie-realtime.service';
import { IContact, IConversation, IMessage, IRecipient } from './messagerie.model';
import { MessagerieService } from './messagerie.service';

@Component({
  selector: 'jhi-messagerie',
  templateUrl: './messagerie.html',
  styleUrl: './messagerie.scss',
  imports: [FormsModule, FontAwesomeModule, TranslateModule, TranslateDirective],
})
export default class Messagerie implements OnInit, OnDestroy {
  readonly conversations = signal<IConversation[]>([]);
  readonly messages = signal<IMessage[]>([]);
  readonly contacts = signal<IContact[]>([]);
  readonly incomingRequests = signal<IContact[]>([]);
  readonly sentRequests = signal<IContact[]>([]);
  readonly recipients = signal<IRecipient[]>([]);
  readonly selectedConversation = signal<IConversation | null>(null);
  readonly draft = signal('');
  readonly recipientQuery = signal('');
  readonly loading = signal(false);
  readonly sending = signal(false);
  readonly error = signal(false);
  readonly feedback = signal<string | null>(null);
  readonly showGroupForm = signal(false);
  readonly groupName = signal('');
  readonly groupQuery = signal('');
  readonly groupCandidates = signal<IRecipient[]>([]);
  readonly groupMembers = signal<string[]>([]);
  readonly memberNoms = signal<Record<string, string>>({});
  readonly unreadTotal = computed(() => this.conversations().reduce((total, conversation) => total + conversation.unreadCount, 0));
  readonly account = inject(AccountService).account;

  private readonly messagerieService = inject(MessagerieService);
  private readonly realtimeService = inject(MessagerieRealtimeService);
  private realtimeSubscription?: Subscription;
  private intervalId: ReturnType<typeof setInterval> | null = null;

  ngOnInit(): void {
    this.loadConversations(true);
    this.loadContacts();
    this.loadRequests();
    this.realtimeSubscription = this.realtimeService.events$.subscribe(event => this.onRealtimeEvent(event));
    this.realtimeService.start();
    // Filet de securite si le flux temps reel est interrompu par un proxy.
    this.intervalId = setInterval(() => this.refresh(), 30000);
  }

  ngOnDestroy(): void {
    this.realtimeSubscription?.unsubscribe();
    this.realtimeService.stop();
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }

  loadConversations(selectFirst = false): void {
    this.messagerieService.conversations().subscribe({
      next: conversations => {
        this.conversations.set(conversations);
        const selected = this.selectedConversation();
        if (selected) {
          const updated = conversations.find(conversation => conversation.id === selected.id) ?? null;
          this.selectedConversation.set(updated);
          if (!updated) {
            this.messages.set([]);
          }
        } else if (selectFirst && conversations.length > 0) {
          this.selectConversation(conversations[0]);
        }
      },
      error: () => this.error.set(true),
    });
  }

  selectConversation(conversation: IConversation): void {
    this.selectedConversation.set(conversation);
    this.loadMessages();
  }

  loadMessages(): void {
    const conversation = this.selectedConversation();
    if (!conversation) {
      return;
    }
    this.loading.set(true);
    this.messagerieService.conversation(conversation.id).subscribe({
      next: messages => {
        this.messages.set(messages);
        this.loading.set(false);
        this.loadConversations();
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  refresh(): void {
    this.loadConversations();
    const conversation = this.selectedConversation();
    if (conversation) {
      this.messagerieService.conversation(conversation.id).subscribe({
        next: messages => this.messages.set(messages),
        error: () => undefined,
      });
    }
  }

  onRealtimeEvent(event: IMessagingEvent): void {
    if (event.type === 'MESSAGE') {
      const payload = event.payload as { conversationId?: number; message?: IMessage } | null;
      if (!payload?.conversationId || !payload.message) {
        return;
      }
      const conversationId = payload.conversationId;
      const message = payload.message;
      if (this.selectedConversation()?.id === conversationId) {
        this.messages.update(messages => (messages.some(item => item.id === message.id) ? messages : [...messages, message]));
        this.messagerieService.markRead(conversationId).subscribe({
          next: () => this.loadConversations(),
          error: () => this.loadConversations(),
        });
      } else {
        this.loadConversations();
      }
      return;
    }
    if (event.type === 'CONVERSATION') {
      this.loadConversations();
      return;
    }
    if (event.type === 'CONTACTS') {
      this.loadContacts();
      this.loadRequests();
    }
  }

  send(): void {
    const conversation = this.selectedConversation();
    const contenu = this.draft().trim();
    if (!conversation || !contenu || this.sending()) {
      return;
    }
    this.sending.set(true);
    this.messagerieService.send(conversation.id, contenu).subscribe({
      next: () => {
        this.draft.set('');
        this.sending.set(false);
        this.loadMessages();
      },
      error: () => {
        this.sending.set(false);
        this.error.set(true);
      },
    });
  }

  deleteConversation(conversation: IConversation, event: Event): void {
    event.stopPropagation();
    if (!window.confirm(`Supprimer la discussion « ${conversation.nom} » ?`)) {
      return;
    }
    this.messagerieService.deleteConversation(conversation.id).subscribe({
      next: () => {
        if (this.selectedConversation()?.id === conversation.id) {
          this.selectedConversation.set(null);
          this.messages.set([]);
        }
        this.feedback.set('messagerie.conversationDeleted');
        this.loadConversations();
      },
    });
  }

  searchRecipients(): void {
    const q = this.recipientQuery().trim();
    if (q.length < 2) {
      this.recipients.set([]);
      return;
    }
    this.messagerieService.recipients(q).subscribe({
      next: recipients => this.recipients.set(recipients),
      error: () => this.recipients.set([]),
    });
  }

  createDirect(recipient: IRecipient): void {
    this.messagerieService.createDirect(recipient.login).subscribe({
      next: conversation => {
        this.recipientQuery.set('');
        this.recipients.set([]);
        this.loadConversations();
        this.selectConversation(conversation);
      },
      error: () => this.error.set(true),
    });
  }

  requestContact(login: string): void {
    this.messagerieService.requestContact(login).subscribe({
      next: () => {
        this.feedback.set('messagerie.requestSent');
        this.loadRequests();
      },
      error: () => this.feedback.set('messagerie.requestError'),
    });
  }

  loadContacts(): void {
    this.messagerieService.contacts().subscribe({
      next: contacts => this.contacts.set(contacts),
      error: () => this.contacts.set([]),
    });
  }

  loadRequests(): void {
    this.messagerieService.incomingRequests().subscribe({
      next: requests => this.incomingRequests.set(requests),
      error: () => this.incomingRequests.set([]),
    });
    this.messagerieService.sentRequests().subscribe({
      next: requests => this.sentRequests.set(requests),
      error: () => this.sentRequests.set([]),
    });
  }

  acceptRequest(request: IContact): void {
    this.messagerieService.acceptRequest(request.id).subscribe({
      next: () => {
        this.feedback.set('messagerie.requestAccepted');
        this.loadRequests();
        this.loadContacts();
      },
    });
  }

  declineRequest(request: IContact): void {
    this.messagerieService.declineRequest(request.id).subscribe({
      next: () => {
        this.feedback.set('messagerie.requestDeclined');
        this.loadRequests();
      },
    });
  }

  blockContact(contact: IContact): void {
    if (!window.confirm(`Bloquer ${contact.nom} ?`)) {
      return;
    }
    this.messagerieService.block(contact.login).subscribe({
      next: () => {
        this.feedback.set('messagerie.contactBlocked');
        this.loadContacts();
      },
    });
  }

  removeContact(contact: IContact): void {
    if (!window.confirm(`Retirer ${contact.nom} de vos contacts ?`)) {
      return;
    }
    this.messagerieService.removeContact(contact.login).subscribe({
      next: () => {
        this.feedback.set('messagerie.contactRemoved');
        this.loadContacts();
      },
    });
  }

  messageContact(contact: IContact): void {
    this.createDirect({ login: contact.login, nom: contact.nom });
  }

  toggleGroupMember(login: string): void {
    if (this.groupMembers().includes(login)) {
      this.groupMembers.update(members => members.filter(member => member !== login));
      return;
    }
    this.addGroupMember({ login, nom: this.nomConnu(login) });
  }

  addGroupMember(recipient: IRecipient): void {
    if (this.groupMembers().includes(recipient.login)) {
      return;
    }
    this.groupMembers.update(members => [...members, recipient.login]);
    this.memberNoms.update(noms => ({ ...noms, [recipient.login]: recipient.nom }));
    this.groupQuery.set('');
    this.groupCandidates.set([]);
  }

  searchGroupCandidates(): void {
    const q = this.groupQuery().trim();
    if (q.length < 2) {
      this.groupCandidates.set([]);
      return;
    }
    this.messagerieService.recipients(q).subscribe({
      next: recipients => this.groupCandidates.set(recipients.filter(recipient => !this.groupMembers().includes(recipient.login))),
      error: () => this.groupCandidates.set([]),
    });
  }

  memberNom(login: string): string {
    return this.memberNoms()[login] ?? login;
  }

  isGroupMember(login: string): boolean {
    return this.groupMembers().includes(login);
  }

  isContact(login: string): boolean {
    return this.contacts().some(contact => contact.login === login);
  }

  hasPendingRequest(login: string): boolean {
    return this.sentRequests().some(request => request.login === login);
  }

  roleLabel(role?: string | null): string {
    const keys: Partial<Record<string, string>> = {
      ROLE_ADMIN: 'messagerie.roles.admin',
      ROLE_DIRECTION: 'messagerie.roles.direction',
      ROLE_PROFESSEUR: 'messagerie.roles.enseignant',
      ROLE_ELEVE: 'messagerie.roles.eleve',
      ROLE_PARENT: 'messagerie.roles.parent',
      ROLE_USER: 'messagerie.roles.user',
    };
    return role ? (keys[role] ?? '') : '';
  }

  createGroup(): void {
    const nom = this.groupName().trim();
    if (!nom || this.groupMembers().length === 0) {
      this.feedback.set('messagerie.groupError');
      return;
    }
    this.messagerieService.createGroup(nom, this.groupMembers()).subscribe({
      next: conversation => {
        this.groupName.set('');
        this.groupMembers.set([]);
        this.memberNoms.set({});
        this.groupQuery.set('');
        this.groupCandidates.set([]);
        this.showGroupForm.set(false);
        this.feedback.set('messagerie.groupCreated');
        this.loadConversations();
        this.selectConversation(conversation);
      },
      error: () => this.feedback.set('messagerie.groupError'),
    });
  }

  isMine(message: IMessage): boolean {
    return message.expediteurLogin === this.account()?.login;
  }

  conversationSubtitle(conversation: IConversation): string {
    if (conversation.type === 'GROUP') {
      return conversation.participants.map(participant => participant.nom).join(', ');
    }
    return conversation.lastMessage ?? '';
  }

  formatDateTime(value?: string | null): string {
    if (!value) {
      return '';
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? '' : date.toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
  }

  initials(name: string): string {
    return name
      .split(/\s+/)
      .filter(part => part.length > 0)
      .slice(0, 2)
      .map(part => part.charAt(0).toUpperCase())
      .join('');
  }

  private nomConnu(login: string): string {
    return (
      this.contacts().find(contact => contact.login === login)?.nom ??
      this.recipients().find(recipient => recipient.login === login)?.nom ??
      login
    );
  }
}
