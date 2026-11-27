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

  it('should load a page of messages with a cursor', () => {
    let hasMore = false;
    service.conversation(4, 10, 30).subscribe(page => (hasMore = page.hasMore));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations/4'));
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('before')).toBe('10');
    expect(req.request.params.get('size')).toBe('30');
    req.flush({
      messages: [{ id: 10, conversationId: 4, expediteurLogin: 'admin', expediteurNom: 'Admin', contenu: 'Ancien' }],
      hasMore: true,
    });

    expect(hasMore).toBe(true);
  });

  it('should send a message in a conversation', () => {
    let sent = false;
    service.send(4, 'Bonjour').subscribe(() => (sent = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations/4/messages'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ contenu: 'Bonjour', attachmentId: null });
    req.flush({ id: 1, conversationId: 4, expediteurLogin: 'admin', expediteurNom: 'Admin', contenu: 'Bonjour' });

    expect(sent).toBe(true);
  });

  it('should send a message with an attachment', () => {
    let sent = false;
    service.send(4, '', 9).subscribe(() => (sent = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/conversations/4/messages'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ contenu: '', attachmentId: 9 });
    req.flush({
      id: 2,
      conversationId: 4,
      expediteurLogin: 'admin',
      expediteurNom: 'Admin',
      contenu: '',
      attachment: { id: 9, nom: 'note.txt', type: 'text/plain', taille: 6, url: '/api/messages/attachments/9' },
    });

    expect(sent).toBe(true);
  });

  it('should upload an attachment', () => {
    const fichier = new File(['preuve'], 'note.txt', { type: 'text/plain' });
    let attachmentId = 0;
    service.uploadAttachment(4, fichier).subscribe(attachment => (attachmentId = attachment.id));

    const req = httpMock.expectOne(request => request.url.endsWith('/attachments'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBe(true);
    const body = req.request.body as FormData;
    expect(body.get('conversationId')).toBe('4');
    expect((body.get('file') as File).name).toBe('note.txt');
    req.flush({ id: 9, nom: 'note.txt', type: 'text/plain', taille: 6, url: '/api/messages/attachments/9' });

    expect(attachmentId).toBe(9);
  });

  it('should download an attachment as a blob', () => {
    let taille = 0;
    service.downloadAttachment(9).subscribe(blob => (taille = blob.size));

    const req = httpMock.expectOne(request => request.url.endsWith('/attachments/9'));
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(new Blob(['preuve']));

    expect(taille).toBeGreaterThan(0);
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
