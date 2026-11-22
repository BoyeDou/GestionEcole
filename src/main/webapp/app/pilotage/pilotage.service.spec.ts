import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { PilotageData } from './pilotage.model';
import { PilotageService } from './pilotage.service';

const sample: PilotageData = {
  effectif: 12,
  enseignants: 4,
  classes: 3,
  recettesEncaissees: 240000,
  recettesAnnulees: 0,
  impayes: 100000,
  tauxRecouvrement: 70.6,
  paiementsMois: 40000,
  absencesMois: 2,
  moyenneGenerale: 12.5,
  effectifsParClasse: [{ id: 1, nom: '6e A', effectif: 12 }],
  derniersPaiements: [
    { id: 1, eleve: 'Awa Test', matricule: 'E001', montant: 20000, datepaiement: '2026-11-01', libelle: 'Mensualité', annule: false },
  ],
  recettesParMois: [{ mois: '2026-11', libelle: 'nov.', montant: 60000 }],
  absencesParClasse: [{ id: 1, nom: '6e A', nombre: 2 }],
};

describe('PilotageService', () => {
  let service: PilotageService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    service = TestBed.inject(PilotageService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should load pilotage indicators', () => {
    let result: PilotageData | null = null;
    service.get().subscribe(data => (result = data));

    const req = httpMock.expectOne(request => request.url.endsWith('api/pilotage'));
    expect(req.request.method).toBe('GET');
    req.flush(sample);

    expect(result).toEqual(sample);
  });
});
