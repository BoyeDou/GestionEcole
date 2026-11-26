import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { MessagerieService } from './messagerie.service';

describe('MessagerieService', () => {
  let service: MessagerieService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(MessagerieService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should load conversations', () => {
    let count = 0;
    service.conversations().subscribe(conversations => (count = conversations.length));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations'));
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1, type: 'DIRECT', nom: 'Awa Diop', participants: [], unreadCount: 1 }]);

    expect(count).toBe(1);
  });

  it('should send a message in a conversation', () => {
    let sent = false;
    service.send(4, 'Bonjour').subscribe(() => (sent = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations/4/messages'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ contenu: 'Bonjour' });
    req.flush({ id: 1, conversationId: 4, expediteurLogin: 'admin', expediteurNom: 'Admin', contenu: 'Bonjour' });

    expect(sent).toBe(true);
  });

  it('should create a group', () => {
    let created = false;
    service.createGroup('Professeurs', ['professeur']).subscribe(() => (created = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations/group'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ nom: 'Professeurs', membres: ['professeur'] });
    req.flush({ id: 5, type: 'GROUP', nom: 'Professeurs', participants: [], unreadCount: 0 });

    expect(created).toBe(true);
  });

  it('should send a contact request', () => {
    let created = false;
    service.requestContact('professeur').subscribe(() => (created = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/contacts/requests'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ login: 'professeur' });
    req.flush({ id: 1, login: 'professeur', nom: 'Awa Diop', statut: 'PENDING' });

    expect(created).toBe(true);
  });
});
