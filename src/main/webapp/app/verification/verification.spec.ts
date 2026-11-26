import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { of, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vitest } from 'vitest';

import Verification from './verification';
import { VerificationService } from './verification.service';

describe('Verification Component', () => {
  let verifier: ReturnType<typeof vitest.fn>;

  beforeEach(() => {
    verifier = vitest.fn();
    TestBed.configureTestingModule({
      imports: [Verification, TranslateModule.forRoot()],
      providers: [
        provideRouter([]),
        { provide: VerificationService, useValue: { verifier } },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => 'jeton-test' } } },
        },
      ],
    });
  });

  function creer(): Verification {
    const fixture = TestBed.createComponent(Verification);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('devrait afficher un bulletin authentique', () => {
    verifier.mockReturnValue(
      of({
        type: 'BULLETIN',
        valide: true,
        statut: 'VALIDE',
        nom: 'Awa Diop',
        matricule: 'DS-2026-001',
        semestre: 1,
        moyenne: 12.5,
        message: 'Bulletin authentique.',
      }),
    );

    const comp = creer();

    expect(comp.etat()).toBe('valide');
    expect(comp.verification()?.nom).toBe('Awa Diop');
    expect(comp.estBulletin()).toBe(true);
  });

  it('devrait afficher un document annule comme authentique', () => {
    verifier.mockReturnValue(
      of({
        type: 'RECU',
        valide: false,
        statut: 'ANNULE',
        nom: 'Awa Diop',
        montant: 1000,
        message: 'Ce recu a ete annule.',
      }),
    );

    const comp = creer();

    expect(comp.etat()).toBe('valide');
    expect(comp.verification()?.valide).toBe(false);
    expect(comp.estRecu()).toBe(true);
  });

  it('devrait afficher un document non reconnu sur une reponse 404', () => {
    verifier.mockReturnValue(throwError(() => ({ status: 404 })));

    const comp = creer();

    expect(comp.etat()).toBe('invalide');
  });

  it('devrait afficher une erreur sur une panne du service', () => {
    verifier.mockReturnValue(throwError(() => ({ status: 500 })));

    const comp = creer();

    expect(comp.etat()).toBe('erreur');
  });
});
