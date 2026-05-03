import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAbsence } from 'app/entities/absence/absence.model';
import { AbsenceService } from 'app/entities/absence/service/absence.service';
import { IBulletin } from 'app/entities/bulletin/bulletin.model';
import { BulletinService } from 'app/entities/bulletin/service/bulletin.service';
import { IPaiement } from 'app/entities/paiement/paiement.model';
import { PaiementService } from 'app/entities/paiement/service/paiement.service';
import { IAnneeScolaire } from '../annee-scolaire.model';
import { AnneeScolaireService } from '../service/annee-scolaire.service';

import { AnneeScolaireFormService } from './annee-scolaire-form.service';
import { AnneeScolaireUpdate } from './annee-scolaire-update';

describe('AnneeScolaire Management Update Component', () => {
  let comp: AnneeScolaireUpdate;
  let fixture: ComponentFixture<AnneeScolaireUpdate>;
  let activatedRoute: ActivatedRoute;
  let anneeScolaireFormService: AnneeScolaireFormService;
  let anneeScolaireService: AnneeScolaireService;
  let bulletinService: BulletinService;
  let paiementService: PaiementService;
  let absenceService: AbsenceService;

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

    fixture = TestBed.createComponent(AnneeScolaireUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    anneeScolaireFormService = TestBed.inject(AnneeScolaireFormService);
    anneeScolaireService = TestBed.inject(AnneeScolaireService);
    bulletinService = TestBed.inject(BulletinService);
    paiementService = TestBed.inject(PaiementService);
    absenceService = TestBed.inject(AbsenceService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Bulletin query and add missing value', () => {
      const anneeScolaire: IAnneeScolaire = { id: 28069 };
      const bulletin: IBulletin = { id: 14908 };
      anneeScolaire.bulletin = bulletin;

      const bulletinCollection: IBulletin[] = [{ id: 14908 }];
      vitest.spyOn(bulletinService, 'query').mockReturnValue(of(new HttpResponse({ body: bulletinCollection })));
      const additionalBulletins = [bulletin];
      const expectedCollection: IBulletin[] = [...additionalBulletins, ...bulletinCollection];
      vitest.spyOn(bulletinService, 'addBulletinToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      expect(bulletinService.query).toHaveBeenCalled();
      expect(bulletinService.addBulletinToCollectionIfMissing).toHaveBeenCalledWith(
        bulletinCollection,
        ...additionalBulletins.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.bulletinsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Paiement query and add missing value', () => {
      const anneeScolaire: IAnneeScolaire = { id: 28069 };
      const paiement: IPaiement = { id: 25893 };
      anneeScolaire.paiement = paiement;

      const paiementCollection: IPaiement[] = [{ id: 25893 }];
      vitest.spyOn(paiementService, 'query').mockReturnValue(of(new HttpResponse({ body: paiementCollection })));
      const additionalPaiements = [paiement];
      const expectedCollection: IPaiement[] = [...additionalPaiements, ...paiementCollection];
      vitest.spyOn(paiementService, 'addPaiementToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      expect(paiementService.query).toHaveBeenCalled();
      expect(paiementService.addPaiementToCollectionIfMissing).toHaveBeenCalledWith(
        paiementCollection,
        ...additionalPaiements.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.paiementsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Absence query and add missing value', () => {
      const anneeScolaire: IAnneeScolaire = { id: 28069 };
      const absence: IAbsence = { id: 3675 };
      anneeScolaire.absence = absence;

      const absenceCollection: IAbsence[] = [{ id: 3675 }];
      vitest.spyOn(absenceService, 'query').mockReturnValue(of(new HttpResponse({ body: absenceCollection })));
      const additionalAbsences = [absence];
      const expectedCollection: IAbsence[] = [...additionalAbsences, ...absenceCollection];
      vitest.spyOn(absenceService, 'addAbsenceToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      expect(absenceService.query).toHaveBeenCalled();
      expect(absenceService.addAbsenceToCollectionIfMissing).toHaveBeenCalledWith(
        absenceCollection,
        ...additionalAbsences.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.absencesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const anneeScolaire: IAnneeScolaire = { id: 28069 };
      const bulletin: IBulletin = { id: 14908 };
      anneeScolaire.bulletin = bulletin;
      const paiement: IPaiement = { id: 25893 };
      anneeScolaire.paiement = paiement;
      const absence: IAbsence = { id: 3675 };
      anneeScolaire.absence = absence;

      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      expect(comp.bulletinsSharedCollection()).toContainEqual(bulletin);
      expect(comp.paiementsSharedCollection()).toContainEqual(paiement);
      expect(comp.absencesSharedCollection()).toContainEqual(absence);
      expect(comp.anneeScolaire).toEqual(anneeScolaire);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAnneeScolaire>();
      const anneeScolaire = { id: 3716 };
      vitest.spyOn(anneeScolaireFormService, 'getAnneeScolaire').mockReturnValue(anneeScolaire);
      vitest.spyOn(anneeScolaireService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(anneeScolaire);
      saveSubject.complete();

      // THEN
      expect(anneeScolaireFormService.getAnneeScolaire).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(anneeScolaireService.update).toHaveBeenCalledWith(expect.objectContaining(anneeScolaire));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAnneeScolaire>();
      const anneeScolaire = { id: 3716 };
      vitest.spyOn(anneeScolaireFormService, 'getAnneeScolaire').mockReturnValue({ id: null });
      vitest.spyOn(anneeScolaireService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ anneeScolaire: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(anneeScolaire);
      saveSubject.complete();

      // THEN
      expect(anneeScolaireFormService.getAnneeScolaire).toHaveBeenCalled();
      expect(anneeScolaireService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAnneeScolaire>();
      const anneeScolaire = { id: 3716 };
      vitest.spyOn(anneeScolaireService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ anneeScolaire });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(anneeScolaireService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareBulletin', () => {
      it('should forward to bulletinService', () => {
        const entity = { id: 14908 };
        const entity2 = { id: 24886 };
        vitest.spyOn(bulletinService, 'compareBulletin');
        comp.compareBulletin(entity, entity2);
        expect(bulletinService.compareBulletin).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePaiement', () => {
      it('should forward to paiementService', () => {
        const entity = { id: 25893 };
        const entity2 = { id: 17769 };
        vitest.spyOn(paiementService, 'comparePaiement');
        comp.comparePaiement(entity, entity2);
        expect(paiementService.comparePaiement).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareAbsence', () => {
      it('should forward to absenceService', () => {
        const entity = { id: 3675 };
        const entity2 = { id: 9045 };
        vitest.spyOn(absenceService, 'compareAbsence');
        comp.compareAbsence(entity, entity2);
        expect(absenceService.compareAbsence).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
