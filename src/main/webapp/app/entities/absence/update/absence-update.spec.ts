import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEleve } from 'app/entities/eleve/eleve.model';
import { EleveService } from 'app/entities/eleve/service/eleve.service';
import { IAbsence } from '../absence.model';
import { AbsenceService } from '../service/absence.service';

import { AbsenceFormService } from './absence-form.service';
import { AbsenceUpdate } from './absence-update';

describe('Absence Management Update Component', () => {
  let comp: AbsenceUpdate;
  let fixture: ComponentFixture<AbsenceUpdate>;
  let activatedRoute: ActivatedRoute;
  let absenceFormService: AbsenceFormService;
  let absenceService: AbsenceService;
  let eleveService: EleveService;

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

    fixture = TestBed.createComponent(AbsenceUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    absenceFormService = TestBed.inject(AbsenceFormService);
    absenceService = TestBed.inject(AbsenceService);
    eleveService = TestBed.inject(EleveService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Eleve query and add missing value', () => {
      const absence: IAbsence = { id: 9045 };
      const eleve: IEleve = { id: 32765 };
      absence.eleve = eleve;

      const eleveCollection: IEleve[] = [{ id: 32765 }];
      vitest.spyOn(eleveService, 'query').mockReturnValue(of(new HttpResponse({ body: eleveCollection })));
      const additionalEleves = [eleve];
      const expectedCollection: IEleve[] = [...additionalEleves, ...eleveCollection];
      vitest.spyOn(eleveService, 'addEleveToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ absence });
      comp.ngOnInit();

      expect(eleveService.query).toHaveBeenCalled();
      expect(eleveService.addEleveToCollectionIfMissing).toHaveBeenCalledWith(
        eleveCollection,
        ...additionalEleves.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.elevesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const absence: IAbsence = { id: 9045 };
      const eleve: IEleve = { id: 32765 };
      absence.eleve = eleve;

      activatedRoute.data = of({ absence });
      comp.ngOnInit();

      expect(comp.elevesSharedCollection()).toContainEqual(eleve);
      expect(comp.absence).toEqual(absence);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAbsence>();
      const absence = { id: 3675 };
      vitest.spyOn(absenceFormService, 'getAbsence').mockReturnValue(absence);
      vitest.spyOn(absenceService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ absence });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(absence);
      saveSubject.complete();

      // THEN
      expect(absenceFormService.getAbsence).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(absenceService.update).toHaveBeenCalledWith(expect.objectContaining(absence));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAbsence>();
      const absence = { id: 3675 };
      vitest.spyOn(absenceFormService, 'getAbsence').mockReturnValue({ id: null });
      vitest.spyOn(absenceService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ absence: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(absence);
      saveSubject.complete();

      // THEN
      expect(absenceFormService.getAbsence).toHaveBeenCalled();
      expect(absenceService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAbsence>();
      const absence = { id: 3675 };
      vitest.spyOn(absenceService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ absence });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(absenceService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareEleve', () => {
      it('should forward to eleveService', () => {
        const entity = { id: 32765 };
        const entity2 = { id: 8086 };
        vitest.spyOn(eleveService, 'compareEleve');
        comp.compareEleve(entity, entity2);
        expect(eleveService.compareEleve).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
