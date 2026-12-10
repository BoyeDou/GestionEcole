import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { GestionEtablissementsService } from './etablissements.service';

describe('GestionEtablissementsService', () => {
  let service: GestionEtablissementsService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        GestionEtablissementsService,
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ApplicationConfigService,
          useValue: { getEndpointFor: (path: string) => `/${path}` },
        },
      ],
    });
    service = TestBed.inject(GestionEtablissementsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('liste toutes les écoles', () => {
    service.lister().subscribe();

    httpMock.expectOne({ method: 'GET', url: '/api/admin/etablissements' }).flush([]);
  });

  it('crée une école', () => {
    service.creer({ code: 'ECOLE2', nom: 'École 2', actif: true }).subscribe();

    const requete = httpMock.expectOne({ method: 'POST', url: '/api/admin/etablissements' });
    expect(requete.request.body).toEqual({ code: 'ECOLE2', nom: 'École 2', actif: true });
    requete.flush({ id: 2, code: 'ECOLE2', nom: 'École 2', actif: true });
  });

  it('modifie une école', () => {
    service.modifier(2, { code: 'ECOLE2', nom: 'École renommée', actif: false }).subscribe();

    const requete = httpMock.expectOne({ method: 'PUT', url: '/api/admin/etablissements/2' });
    expect(requete.request.body.actif).toBe(false);
    requete.flush({ id: 2, code: 'ECOLE2', nom: 'École renommée', actif: false });
  });
});
