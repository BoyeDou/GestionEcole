import { afterEach, beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';

import { AccountService } from 'app/core/auth/account.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { EtablissementService } from './etablissement.service';
import { ETABLISSEMENT_STORAGE_KEY } from './etablissement.constants';

describe('EtablissementService', () => {
  let service: EtablissementService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EtablissementService,
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: AccountService,
          useValue: {
            account: signal({ login: 'admin', authorities: ['ROLE_SUPER_ADMIN'] }),
            hasAnyAuthority: (authority: string) => authority === 'ROLE_SUPER_ADMIN',
          },
        },
        {
          provide: ApplicationConfigService,
          useValue: { getEndpointFor: (path: string) => `/${path}` },
        },
      ],
    });
    service = TestBed.inject(EtablissementService);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.removeItem(ETABLISSEMENT_STORAGE_KEY);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.removeItem(ETABLISSEMENT_STORAGE_KEY);
  });

  it('charge l’établissement courant et la liste pour un super-admin', () => {
    service.charger();

    httpMock.expectOne('/api/etablissements/current').flush({ id: 1, code: 'DOUSCHOOL', nom: 'Dou School', actif: true });
    httpMock.expectOne('/api/etablissements').flush([
      { id: 1, code: 'DOUSCHOOL', nom: 'Dou School', actif: true },
      { id: 2, code: 'ECOLE2', nom: 'École 2', actif: true },
    ]);

    expect(service.current()?.nom).toBe('Dou School');
    expect(service.etablissements().length).toBe(2);
  });

  it('ne recharge pas deux fois pour le même utilisateur', () => {
    service.charger();
    httpMock.expectOne('/api/etablissements/current').flush({ id: 1, code: 'DOUSCHOOL', nom: 'Dou School', actif: true });
    httpMock.expectOne('/api/etablissements').flush([]);

    service.charger();

    httpMock.expectNone('/api/etablissements/current');
  });

  it('ne charge pas la liste des écoles pour un utilisateur ordinaire', () => {
    const accountService = TestBed.inject(AccountService);
    vitest.spyOn(accountService, 'hasAnyAuthority').mockReturnValue(false);

    service.charger();

    httpMock.expectOne('/api/etablissements/current').flush({ id: 1, code: 'DOUSCHOOL', nom: 'Dou School', actif: true });
    httpMock.expectNone('/api/etablissements');
  });

  it('efface la sélection courante', () => {
    localStorage.setItem(ETABLISSEMENT_STORAGE_KEY, '2');

    service.effacerSelection();

    expect(localStorage.getItem(ETABLISSEMENT_STORAGE_KEY)).toBeNull();
  });
});
