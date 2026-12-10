import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';

import { EtablissementService } from 'app/core/etablissement/etablissement.service';
import { Etablissement } from 'app/core/etablissement/etablissement.constants';

import Etablissements from './etablissements';
import { GestionEtablissementsService } from './etablissements.service';

const ECOLE_1: Etablissement = { id: 1, code: 'DOUSCHOOL', nom: 'Dou School', actif: true };
const ECOLE_2: Etablissement = { id: 2, code: 'ECOLE2', nom: 'École 2', actif: true };

describe('Etablissements (admin)', () => {
  let comp: Etablissements;
  let gestion: GestionEtablissementsService;
  let selection: { rafraichir: ReturnType<typeof vitest.fn> };

  beforeEach(() => {
    selection = { rafraichir: vitest.fn() };
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        {
          provide: GestionEtablissementsService,
          useValue: {
            lister: vitest.fn(() => of([ECOLE_1, ECOLE_2])),
            creer: vitest.fn(() => of(ECOLE_2)),
            modifier: vitest.fn(() => of({ ...ECOLE_2, actif: false })),
          },
        },
        { provide: EtablissementService, useValue: selection },
      ],
    });
    comp = TestBed.createComponent(Etablissements).componentInstance;
    gestion = TestBed.inject(GestionEtablissementsService);
  });

  it('charge la liste à l’initialisation', () => {
    comp.ngOnInit();

    expect(comp.etablissements().length).toBe(2);
  });

  it('crée une école depuis le formulaire', () => {
    comp.nouvelle();
    comp.formulaire.setValue({
      code: 'ECOLE3',
      nom: 'École 3',
      adresse: '',
      telephone: '',
      email: '',
      logoUrl: '',
      actif: true,
    });

    comp.enregistrer();

    expect(gestion.creer).toHaveBeenCalledWith(expect.objectContaining({ code: 'ECOLE3', nom: 'École 3', adresse: null, actif: true }));
    expect(selection.rafraichir).toHaveBeenCalled();
  });

  it('désactive une école en conservant ses données', () => {
    comp.basculerActif(ECOLE_2);

    expect(gestion.modifier).toHaveBeenCalledWith(2, expect.objectContaining({ code: 'ECOLE2', actif: false }));
  });

  it('protège l’école par défaut', () => {
    expect(comp.estEcoleParDefaut(ECOLE_1)).toBe(true);
    expect(comp.estEcoleParDefaut(ECOLE_2)).toBe(false);
  });
});
