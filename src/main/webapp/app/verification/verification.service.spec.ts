import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { VerificationService } from './verification.service';

describe('VerificationService', () => {
  let service: VerificationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(VerificationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('devrait appeler la verification publique', () => {
    let nom = '';
    service.verifier('jeton-test').subscribe(verification => (nom = verification.nom));

    const req = httpMock.expectOne(request => request.url.endsWith('verification/jeton-test'));
    expect(req.request.method).toBe('GET');
    req.flush({ type: 'BULLETIN', valide: true, statut: 'VALIDE', nom: 'Awa Diop' });

    expect(nom).toBe('Awa Diop');
  });
});
