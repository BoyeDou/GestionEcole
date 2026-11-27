import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { AnnonceService } from './annonce.service';

describe('AnnonceService', () => {
  let service: AnnonceService;
  let httpMock: HttpTestingController;

  const annonce = {
    id: 1,
    titre: 'RentrÃ©e',
    contenu: 'La rentrÃ©e est fixÃ©e au 1er octobre.',
    auteurLogin: 'admin',
    dateCreation: '2026-11-27T10:00:00Z',
    epinglee: true,
    archive: false,
    roles: [],
    classes: [],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(AnnonceService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('devrait charger les annonces visibles', () => {
    let total = 0;
    service.list().subscribe(annonces => (total = annonces.length));

    const req = httpMock.expectOne(request => request.url.endsWith('api/annonces'));
    expect(req.request.method).toBe('GET');
    req.flush([annonce]);

    expect(total).toBe(1);
  });

  it('devrait creer une annonce', () => {
    let cree = false;
    service
      .create({ titre: 'RentrÃ©e', contenu: 'Contenu', roles: ['ROLE_ELEVE'], classeIds: [], epinglee: false })
      .subscribe(() => (cree = true));

    const req = httpMock.expectOne(request => request.url.endsWith('api/annonces'));
    expect(req.request.method).toBe('POST');
    expect(req.request.body.titre).toBe('RentrÃ©e');
    req.flush(annonce);

    expect(cree).toBe(true);
  });

  it('devrait archiver une annonce', () => {
    let archive = false;
    service.archive(1).subscribe(() => (archive = true));

    const req = httpMock.expectOne(request => request.url.endsWith('annonces/1'));
    expect(req.request.method).toBe('DELETE');
    req.flush({});

    expect(archive).toBe(true);
  });
});
