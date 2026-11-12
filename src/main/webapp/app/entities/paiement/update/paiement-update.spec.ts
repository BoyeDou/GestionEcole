import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IFacturesEleve, IPaiement } from '../paiement.model';
import { PaiementService } from '../service/paiement.service';

import { PaiementFormService } from './paiement-form.service';
import { PaiementUpdate } from './paiement-update';

describe('Paiement Management Update Component', () => {
  let comp: PaiementUpdate;
  let fixture: ComponentFixture<PaiementUpdate>;
  let activatedRoute: ActivatedRoute;
  let paiementFormService: PaiementFormService;
  let paiementService: PaiementService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(PaiementUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    paiementFormService = TestBed.inject(PaiementFormService);
    paiementService = TestBed.inject(PaiementService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const paiement: IPaiement = { id: 17769, montant: 50000 };

      activatedRoute.data = of({ paiement });
      comp.ngOnInit();

      expect(comp.paiement).toEqual(paiement);
      expect(comp.editForm.controls.montant.value).toEqual(50000);
    });

    it('should set today as payment date for a new payment', () => {
      activatedRoute.data = of({ paiement: null });
      comp.ngOnInit();

      expect(comp.editForm.controls.datepaiement.value).not.toBeNull();
      expect(comp.editForm.controls.modepaiement.value).toEqual('Espèces');
    });
  });

  describe('rechercher', () => {
    it('should load the student invoices by matricule', () => {
      const result: IFacturesEleve = {
        eleve: { id: 32765, matricule: 'EDS121292', prenom: 'Doudou', nom: 'Sene' },
        factures: [
          { code: 'INSCRIPTION', libelle: 'Inscription', montant: 50000, payee: false },
          { code: 'MENSUALITE_10', libelle: 'Mensualité Octobre', montant: 20000, payee: true },
        ],
      };
      vitest.spyOn(paiementService, 'factures').mockReturnValue(of(result));
      comp.rechercheMatricule.setValue('EDS121292');
      comp.rechercher();

      expect(paiementService.factures).toHaveBeenCalledWith('EDS121292');
      expect(comp.eleveTrouve()).toEqual(result.eleve);
      expect(comp.factures()).toEqual(result.factures);
      expect(comp.editForm.controls.eleve.value).toEqual(expect.objectContaining({ id: 32765 }));
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPaiement>();
      const paiement = { id: 25893 };
      vitest.spyOn(paiementFormService, 'getPaiement').mockReturnValue(paiement);
      vitest.spyOn(paiementService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paiement });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(paiement);
      saveSubject.complete();

      // THEN
      expect(paiementFormService.getPaiement).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(paiementService.update).toHaveBeenCalledWith(expect.objectContaining(paiement));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPaiement>();
      const paiement = { id: 25893 };
      vitest.spyOn(paiementFormService, 'getPaiement').mockReturnValue({ id: null });
      vitest.spyOn(paiementService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paiement: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(paiement);
      saveSubject.complete();

      // THEN
      expect(paiementFormService.getPaiement).toHaveBeenCalled();
      expect(paiementService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IPaiement>();
      const paiement = { id: 25893 };
      vitest.spyOn(paiementService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ paiement });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(paiementService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
