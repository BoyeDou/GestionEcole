import { TestBed } from '@angular/core/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faBell, faCalendarAlt, faCoins, faSync, faTriangleExclamation, faUsers } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it } from 'vitest';

import Pilotage from './pilotage';
import { PilotageData } from './pilotage.model';
import { PilotageService } from './pilotage.service';

const sample: PilotageData = {
  effectif: 12,
  enseignants: 4,
  classes: 3,
  recettesEncaissees: 240000,
  recettesAnnulees: 20000,
  impayes: 100000,
  tauxRecouvrement: 70.6,
  paiementsMois: 40000,
  absencesMois: 2,
  moyenneGenerale: 12.5,
  effectifsParClasse: [{ id: 1, nom: '6e A', effectif: 12 }],
  derniersPaiements: [
    { id: 1, eleve: 'Awa Test', matricule: 'E001', montant: 20000, datepaiement: '2026-11-01', libelle: 'Mensualité', annule: false },
  ],
  recettesParMois: [
    { mois: '2026-10', libelle: 'oct.', montant: 40000 },
    { mois: '2026-11', libelle: 'nov.', montant: 60000 },
  ],
  absencesParClasse: [{ id: 1, nom: '6e A', nombre: 2 }],
};

describe('Pilotage Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Pilotage, TranslateModule.forRoot()],
      providers: [{ provide: PilotageService, useValue: { get: () => of(sample) } }],
    }).compileComponents();

    TestBed.inject(FaIconLibrary).addIcons(faBell, faCalendarAlt, faCoins, faSync, faTriangleExclamation, faUsers);
  });

  it('should load indicators on init', () => {
    const fixture = TestBed.createComponent(Pilotage);
    fixture.detectChanges();

    expect(fixture.componentInstance.data()).toEqual(sample);
  });

  it('should format amounts and rates', () => {
    const fixture = TestBed.createComponent(Pilotage);
    const component = fixture.componentInstance;

    expect(component.formatMontant(240000)).toContain('240');
    expect(component.formatMontant(240000)).toContain('F');
    expect(component.formatTaux(70.6)).toContain('70,6');
    expect(component.formatMoyenne(12.5)).toContain('12,5');
    expect(component.formatMontant(null)).toBe('—');
  });
});
