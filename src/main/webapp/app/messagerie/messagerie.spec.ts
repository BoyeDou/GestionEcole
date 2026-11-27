import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import {
  faBan,
  faEnvelope,
  faPaperPlane,
  faPaperclip,
  faPlus,
  faTimes,
  faTrashAlt,
  faUserPlus,
  faUsers,
} from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { Subject, of } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vitest } from 'vitest';

import { AccountService } from 'app/core/auth/account.service';

import Messagerie from './messagerie';
import { IMessagingEvent, MessagerieRealtimeService } from './messagerie-realtime.service';
import { MessagerieService } from './messagerie.service';

vitest.useFakeTimers();

describe('Messagerie Component', () => {
  let comp: Messagerie;
  let realtimeEvents: Subject<IMessagingEvent>;
  const conversation = {
    id: 1,
    type: 'DIRECT',
    nom: 'Awa Diop',
    participants: [
      { login: 'admin', nom: 'Admin' },
      { login: 'professeur', nom: 'Awa Diop' },
    ],
    lastMessage: 'Bonjour',
    lastDate: '2026-11-22T10:00:00Z',
    unreadCount: 1,
  };
  const message = {
    id: 1,
    conversationId: 1,
    expediteurLogin: 'admin',
    expediteurNom: 'Admin',
    contenu: 'Bonjour',
    dateEnvoi: '2026-11-22T10:00:00Z',
  };
  const contact = { id: 1, login: 'professeur', nom: 'Awa Diop', statut: 'ACCEPTED' };

  const service = {
    conversations: () => of([conversation]),
    conversation: vitest.fn(() => of({ messages: [message], hasMore: false })),
    send: () => of(message),
    uploadAttachment: () => of({ id: 9, nom: 'note.txt', type: 'text/plain', taille: 6, url: '/api/messages/attachments/9' }),
    downloadAttachment: () => of(new Blob(['preuve'])),
    createDirect: () => of(conversation),
    createGroup: () => of({ ...conversation, id: 2, type: 'GROUP', nom: 'Groupe' }),
    deleteConversation: () => of({}),
    contacts: () => of([contact]),
    incomingRequests: () => of([contact]),
    sentRequests: () => of([]),
    recipients: () => of([{ login: 'professeur', nom: 'Awa Diop', role: 'ROLE_PROFESSEUR' }]),
    requestContact: () => of(contact),
    acceptRequest: () => of({}),
    declineRequest: () => of({}),
    block: () => of({}),
    removeContact: () => of({}),
    unreadCount: () => of({ count: 1 }),
    markRead: () => of({}),
  };

  beforeEach(async () => {
    realtimeEvents = new Subject<IMessagingEvent>();
    const realtime = {
      events$: realtimeEvents.asObservable(),
      start: vitest.fn(),
      stop: vitest.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [Messagerie, TranslateModule.forRoot()],
      providers: [
        { provide: MessagerieService, useValue: service },
        { provide: MessagerieRealtimeService, useValue: realtime },
        { provide: AccountService, useValue: { account: signal({ login: 'admin' }) } },
      ],
    }).compileComponents();

    TestBed.inject(FaIconLibrary).addIcons(faBan, faEnvelope, faPaperPlane, faPaperclip, faPlus, faTimes, faTrashAlt, faUserPlus, faUsers);
    comp = TestBed.createComponent(Messagerie).componentInstance;
    comp.ngOnInit();
  });

  afterEach(() => {
    comp.ngOnDestroy();
  });

  it('should load conversations, contacts and the first thread', () => {
    expect(comp.conversations().length).toBe(1);
    expect(comp.selectedConversation()?.id).toBe(1);
    expect(comp.messages().length).toBe(1);
    expect(comp.contacts().length).toBe(1);
    expect(comp.incomingRequests().length).toBe(1);
    expect(comp.unreadTotal()).toBe(1);
  });

  it('should load older messages with the cursor', () => {
    const ancien = { ...message, id: 0, contenu: 'Message ancien' };
    service.conversation.mockReturnValueOnce(of({ messages: [ancien], hasMore: false }));
    comp.hasMoreOlder.set(true);

    comp.loadOlder();

    expect(comp.messages()[0].contenu).toBe('Message ancien');
    expect(comp.hasMoreOlder()).toBe(false);
  });

  it('should send the draft message', () => {
    comp.draft.set('Nouveau message');
    comp.send();

    expect(comp.draft()).toBe('');
  });

  it('should append a message received in realtime on the open conversation', () => {
    const recu = { ...message, id: 99, contenu: 'Message temps reel' };

    realtimeEvents.next({ type: 'MESSAGE', payload: { conversationId: 1, message: recu } });

    expect(comp.messages().some(item => item.id === 99)).toBe(true);
    expect(comp.messages().at(-1)?.contenu).toBe('Message temps reel');
  });

  it('should send an attachment without text', () => {
    comp.selectedFile.set(new File(['preuve'], 'note.txt', { type: 'text/plain' }));
    comp.draft.set('');
    comp.send();

    expect(comp.selectedFile()).toBeNull();
    expect(comp.draft()).toBe('');
  });

  it('should search recipients by name', () => {
    comp.recipientQuery.set('Awa');
    comp.searchRecipients();

    expect(comp.recipients().length).toBe(1);
    expect(comp.recipients()[0].nom).toBe('Awa Diop');
  });

  it('should translate the role displayed under the name', () => {
    expect(comp.roleLabel('ROLE_PROFESSEUR')).toBe('messagerie.roles.enseignant');
    expect(comp.roleLabel('ROLE_ELEVE')).toBe('messagerie.roles.eleve');
    expect(comp.roleLabel('ROLE_PARENT')).toBe('messagerie.roles.parent');
    expect(comp.roleLabel(null)).toBe('');
  });

  it('should create a group with selected members', () => {
    comp.groupName.set('Groupe test');
    comp.toggleGroupMember('professeur');
    comp.createGroup();

    expect(comp.groupName()).toBe('');
    expect(comp.groupMembers().length).toBe(0);
  });
});
