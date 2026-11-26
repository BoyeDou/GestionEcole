import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faBan, faEnvelope, faPaperPlane, faPlus, faTimes, faTrashAlt, faUserPlus, faUsers } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vitest } from 'vitest';

import { AccountService } from 'app/core/auth/account.service';

import Messagerie from './messagerie';
import { MessagerieService } from './messagerie.service';

vitest.useFakeTimers();

describe('Messagerie Component', () => {
  let comp: Messagerie;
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
    conversation: () => of([message]),
    send: () => of(message),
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
    await TestBed.configureTestingModule({
      imports: [Messagerie, TranslateModule.forRoot()],
      providers: [
        { provide: MessagerieService, useValue: service },
        { provide: AccountService, useValue: { account: signal({ login: 'admin' }) } },
      ],
    }).compileComponents();

    TestBed.inject(FaIconLibrary).addIcons(faBan, faEnvelope, faPaperPlane, faPlus, faTimes, faTrashAlt, faUserPlus, faUsers);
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

  it('should send the draft message', () => {
    comp.draft.set('Nouveau message');
    comp.send();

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
