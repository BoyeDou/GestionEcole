import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEleve } from '../eleve.model';
import { EleveService } from '../service/eleve.service';

import { EleveFormService } from './eleve-form.service';
import { EleveUpdate } from './eleve-update';

describe('Eleve Management Update Component', () => {
  let comp: EleveUpdate;
  let fixture: ComponentFixture<EleveUpdate>;
  let activatedRoute: ActivatedRoute;
  let eleveFormService: EleveFormService;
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

    fixture = TestBed.createComponent(EleveUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    eleveFormService = TestBed.inject(EleveFormService);
    eleveService = TestBed.inject(EleveService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const eleve: IEleve = { id: 8086 };

      activatedRoute.data = of({ eleve });
      comp.ngOnInit();

      expect(comp.eleve).toEqual(eleve);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEleve>();
      const eleve = { id: 32765 };
      vitest.spyOn(eleveFormService, 'getEleve').mockReturnValue(eleve);
      vitest.spyOn(eleveService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ eleve });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(eleve);
      saveSubject.complete();

      // THEN
      expect(eleveFormService.getEleve).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(eleveService.update).toHaveBeenCalledWith(expect.objectContaining(eleve));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEleve>();
      const eleve = { id: 32765 };
      vitest.spyOn(eleveFormService, 'getEleve').mockReturnValue({ id: null });
      vitest.spyOn(eleveService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ eleve: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(eleve);
      saveSubject.complete();

      // THEN
      expect(eleveFormService.getEleve).toHaveBeenCalled();
      expect(eleveService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEleve>();
      const eleve = { id: 32765 };
      vitest.spyOn(eleveService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ eleve });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(eleveService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
