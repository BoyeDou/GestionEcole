import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEleve } from 'app/entities/eleve/eleve.model';
import { EleveService } from 'app/entities/eleve/service/eleve.service';
import { IBulletin } from '../bulletin.model';
import { BulletinService } from '../service/bulletin.service';

import { BulletinFormService } from './bulletin-form.service';
import { BulletinUpdate } from './bulletin-update';

describe('Bulletin Management Update Component', () => {
  let comp: BulletinUpdate;
  let fixture: ComponentFixture<BulletinUpdate>;
  let activatedRoute: ActivatedRoute;
  let bulletinFormService: BulletinFormService;
  let bulletinService: BulletinService;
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

    fixture = TestBed.createComponent(BulletinUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    bulletinFormService = TestBed.inject(BulletinFormService);
    bulletinService = TestBed.inject(BulletinService);
    eleveService = TestBed.inject(EleveService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Eleve query and add missing value', () => {
      const bulletin: IBulletin = { id: 24886 };
      const eleve: IEleve = { id: 32765 };
      bulletin.eleve = eleve;

      const eleveCollection: IEleve[] = [{ id: 32765 }];
      vitest.spyOn(eleveService, 'query').mockReturnValue(of(new HttpResponse({ body: eleveCollection })));
      const additionalEleves = [eleve];
      const expectedCollection: IEleve[] = [...additionalEleves, ...eleveCollection];
      vitest.spyOn(eleveService, 'addEleveToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ bulletin });
      comp.ngOnInit();

      expect(eleveService.query).toHaveBeenCalled();
      expect(eleveService.addEleveToCollectionIfMissing).toHaveBeenCalledWith(
        eleveCollection,
        ...additionalEleves.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.elevesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const bulletin: IBulletin = { id: 24886 };
      const eleve: IEleve = { id: 32765 };
      bulletin.eleve = eleve;

      activatedRoute.data = of({ bulletin });
      comp.ngOnInit();

      expect(comp.elevesSharedCollection()).toContainEqual(eleve);
      expect(comp.bulletin).toEqual(bulletin);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IBulletin>();
      const bulletin = { id: 14908 };
      vitest.spyOn(bulletinFormService, 'getBulletin').mockReturnValue(bulletin);
      vitest.spyOn(bulletinService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ bulletin });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(bulletin);
      saveSubject.complete();

      // THEN
      expect(bulletinFormService.getBulletin).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(bulletinService.update).toHaveBeenCalledWith(expect.objectContaining(bulletin));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IBulletin>();
      const bulletin = { id: 14908 };
      vitest.spyOn(bulletinFormService, 'getBulletin').mockReturnValue({ id: null });
      vitest.spyOn(bulletinService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ bulletin: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(bulletin);
      saveSubject.complete();

      // THEN
      expect(bulletinFormService.getBulletin).toHaveBeenCalled();
      expect(bulletinService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IBulletin>();
      const bulletin = { id: 14908 };
      vitest.spyOn(bulletinService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ bulletin });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(bulletinService.update).toHaveBeenCalled();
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
