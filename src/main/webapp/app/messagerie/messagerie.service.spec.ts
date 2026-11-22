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

    const req = httpMock.expectOne(request => request.url.endsWith('api/messages'));
    expect(req.request.method).toBe('GET');
    req.flush([{ otherLogin: 'professeur', otherName: 'Awa Diop', lastMessage: 'Bonjour', unreadCount: 1 }]);

    expect(count).toBe(1);
  });

  it('should send a message', () => {
    let sent = false;
    service.send('professeur', 'Bonjour').subscribe(() => (sent = true));

    const req = httpMock.expectOne(request => request.url.endsWith('api/messages'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ destinataireLogin: 'professeur', contenu: 'Bonjour' });
    req.flush({ id: 1, expediteurLogin: 'admin', destinataireLogin: 'professeur', contenu: 'Bonjour', lu: false });

    expect(sent).toBe(true);
  });

  it('should search recipients', () => {
    let count = 0;
    service.recipients('Awa').subscribe(recipients => (count = recipients.length));

    const req = httpMock.expectOne(request => request.url.endsWith('/recipients') && request.params.get('q') === 'Awa');
    req.flush([{ login: 'professeur', nom: 'Awa Diop', authorities: ['ROLE_PROFESSEUR'] }]);

    expect(count).toBe(1);
  });
});
