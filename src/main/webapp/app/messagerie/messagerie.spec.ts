import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faPaperPlane } from '@fortawesome/free-solid-svg-icons';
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
    otherLogin: 'professeur',
    otherName: 'Awa Diop',
    lastMessage: 'Bonjour',
    lastDate: '2026-11-22T10:00:00Z',
    unreadCount: 1,
  };
  const message = {
    id: 1,
    expediteurLogin: 'admin',
    destinataireLogin: 'professeur',
    contenu: 'Bonjour',
    dateEnvoi: '2026-11-22T10:00:00Z',
    lu: false,
  };

  const service = {
    conversations: () => of([conversation]),
    conversation: () => of([message]),
    send: () => of(message),
    recipients: () => of([{ login: 'professeur', nom: 'Awa Diop', authorities: ['ROLE_PROFESSEUR'] }]),
    markRead: () => of({}),
    unreadCount: () => of({ count: 1 }),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Messagerie, TranslateModule.forRoot()],
      providers: [
        { provide: MessagerieService, useValue: service },
        { provide: AccountService, useValue: { account: signal({ login: 'admin' }) } },
      ],
    }).compileComponents();

    TestBed.inject(FaIconLibrary).addIcons(faPaperPlane);
    comp = TestBed.createComponent(Messagerie).componentInstance;
    comp.ngOnInit();
  });

  afterEach(() => {
    comp.ngOnDestroy();
  });

  it('should load conversations and select the first one', () => {
    expect(comp.conversations().length).toBe(1);
    expect(comp.selectedLogin()).toBe('professeur');
    expect(comp.messages().length).toBe(1);
    expect(comp.unreadTotal()).toBe(1);
  });

  it('should send the draft message', () => {
    comp.draft.set('Nouveau message');
    comp.send();

    expect(comp.draft()).toBe('');
  });

  it('should search recipients', () => {
    comp.recipientQuery.set('Awa');
    comp.searchRecipients();

    expect(comp.recipients().length).toBe(1);
  });
});
