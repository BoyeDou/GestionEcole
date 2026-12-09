import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ETABLISSEMENT_STORAGE_KEY } from 'app/core/etablissement/etablissement.constants';

import { tenantInterceptor } from './tenant.interceptor';

describe('tenantInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([tenantInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.removeItem(ETABLISSEMENT_STORAGE_KEY);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.removeItem(ETABLISSEMENT_STORAGE_KEY);
  });

  it('ajoute l’en-tête sur les appels métier', () => {
    localStorage.setItem(ETABLISSEMENT_STORAGE_KEY, '2');

    http.get('/api/eleves').subscribe();

    const requete = httpMock.expectOne('/api/eleves');
    expect(requete.request.headers.get('X-Etablissement-Id')).toBe('2');
    requete.flush([]);
  });

  it('ne modifie pas les appels de compte et d’authentification', () => {
    localStorage.setItem(ETABLISSEMENT_STORAGE_KEY, '2');

    http.post('/api/authenticate', {}).subscribe();
    http.get('/api/account').subscribe();

    const authentification = httpMock.expectOne('/api/authenticate');
    const compte = httpMock.expectOne('/api/account');
    expect(authentification.request.headers.has('X-Etablissement-Id')).toBe(false);
    expect(compte.request.headers.has('X-Etablissement-Id')).toBe(false);
    authentification.flush({});
    compte.flush({});
  });
});
