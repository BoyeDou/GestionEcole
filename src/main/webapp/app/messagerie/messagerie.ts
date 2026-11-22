import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

import { IConversation, IMessage, IRecipient } from './messagerie.model';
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
  readonly recipients = signal<IRecipient[]>([]);
  readonly selectedLogin = signal<string | null>(null);
  readonly selectedName = signal('');
  readonly draft = signal('');
  readonly recipientQuery = signal('');
  readonly loading = signal(false);
  readonly sending = signal(false);
  readonly error = signal(false);
  readonly unreadTotal = computed(() => this.conversations().reduce((total, conversation) => total + conversation.unreadCount, 0));

  readonly account = inject(AccountService).account;

  private readonly messagerieService = inject(MessagerieService);
  private intervalId: ReturnType<typeof setInterval> | null = null;

  ngOnInit(): void {
    this.loadConversations(true);
    this.intervalId = setInterval(() => this.refresh(), 3000);
  }

  ngOnDestroy(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }

  loadConversations(selectFirst = false): void {
    this.messagerieService.conversations().subscribe({
      next: conversations => {
        this.conversations.set(conversations);
        if (selectFirst && !this.selectedLogin() && conversations.length > 0) {
          this.selectConversation(conversations[0]);
          return;
        }
        const selected = conversations.find(conversation => conversation.otherLogin === this.selectedLogin());
        if (selected) {
          this.selectedName.set(selected.otherName);
        }
      },
      error: () => this.error.set(true),
    });
  }

  selectConversation(conversation: IConversation): void {
    this.selectedLogin.set(conversation.otherLogin);
    this.selectedName.set(conversation.otherName);
    this.recipients.set([]);
    this.recipientQuery.set('');
    this.loadMessages();
  }

  loadMessages(): void {
    const login = this.selectedLogin();
    if (!login) {
      return;
    }
    this.loading.set(true);
    this.messagerieService.conversation(login).subscribe({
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
    const login = this.selectedLogin();
    if (login) {
      this.messagerieService.conversation(login).subscribe({
        next: messages => this.messages.set(messages),
        error: () => undefined,
      });
    }
  }

  send(): void {
    const login = this.selectedLogin();
    const contenu = this.draft().trim();
    if (!login || !contenu || this.sending()) {
      return;
    }
    this.sending.set(true);
    this.messagerieService.send(login, contenu).subscribe({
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

  startConversation(recipient: IRecipient): void {
    this.selectedLogin.set(recipient.login);
    this.selectedName.set(recipient.nom);
    this.recipients.set([]);
    this.recipientQuery.set('');
    this.loadMessages();
  }

  isMine(message: IMessage): boolean {
    return message.expediteurLogin === this.account()?.login;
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
      .map(part => part[0]?.toUpperCase() ?? '')
      .join('');
  }
}
