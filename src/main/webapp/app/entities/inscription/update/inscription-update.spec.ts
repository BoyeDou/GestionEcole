import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IClasse } from 'app/entities/classe/classe.model';
import { ClasseService } from 'app/entities/classe/service/classe.service';
import { IEleve } from 'app/entities/eleve/eleve.model';
import { EleveService } from 'app/entities/eleve/service/eleve.service';
import { IInscription } from '../inscription.model';
import { InscriptionService } from '../service/inscription.service';

import { InscriptionFormService } from './inscription-form.service';
import { InscriptionUpdate } from './inscription-update';

describe('Inscription Management Update Component', () => {
  let comp: InscriptionUpdate;
  let fixture: ComponentFixture<InscriptionUpdate>;
  let activatedRoute: ActivatedRoute;
  let inscriptionFormService: InscriptionFormService;
  let inscriptionService: InscriptionService;
  let classeService: ClasseService;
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

    fixture = TestBed.createComponent(InscriptionUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    inscriptionFormService = TestBed.inject(InscriptionFormService);
    inscriptionService = TestBed.inject(InscriptionService);
    classeService = TestBed.inject(ClasseService);
    eleveService = TestBed.inject(EleveService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Classe query and add missing value', () => {
      const inscription: IInscription = { id: 30681 };
      const classe: IClasse = { id: 23082 };
      inscription.classe = classe;

      const classeCollection: IClasse[] = [{ id: 23082 }];
      vitest.spyOn(classeService, 'query').mockReturnValue(of(new HttpResponse({ body: classeCollection })));
      const additionalClasses = [classe];
      const expectedCollection: IClasse[] = [...additionalClasses, ...classeCollection];
      vitest.spyOn(classeService, 'addClasseToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ inscription });
      comp.ngOnInit();

      expect(classeService.query).toHaveBeenCalled();
      expect(classeService.addClasseToCollectionIfMissing).toHaveBeenCalledWith(
        classeCollection,
        ...additionalClasses.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.classesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Eleve query and add missing value', () => {
      const inscription: IInscription = { id: 30681 };
      const eleve: IEleve = { id: 32765 };
      inscription.eleve = eleve;

      const eleveCollection: IEleve[] = [{ id: 32765 }];
      vitest.spyOn(eleveService, 'query').mockReturnValue(of(new HttpResponse({ body: eleveCollection })));
      const additionalEleves = [eleve];
      const expectedCollection: IEleve[] = [...additionalEleves, ...eleveCollection];
      vitest.spyOn(eleveService, 'addEleveToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ inscription });
      comp.ngOnInit();

      expect(eleveService.query).toHaveBeenCalled();
      expect(eleveService.addEleveToCollectionIfMissing).toHaveBeenCalledWith(
        eleveCollection,
        ...additionalEleves.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.elevesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const inscription: IInscription = { id: 30681 };
      const classe: IClasse = { id: 23082 };
      inscription.classe = classe;
      const eleve: IEleve = { id: 32765 };
      inscription.eleve = eleve;

      activatedRoute.data = of({ inscription });
      comp.ngOnInit();

      expect(comp.classesSharedCollection()).toContainEqual(classe);
      expect(comp.elevesSharedCollection()).toContainEqual(eleve);
      expect(comp.inscription).toEqual(inscription);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IInscription>();
      const inscription = { id: 22130 };
      vitest.spyOn(inscriptionFormService, 'getInscription').mockReturnValue(inscription);
      vitest.spyOn(inscriptionService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inscription });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(inscription);
      saveSubject.complete();

      // THEN
      expect(inscriptionFormService.getInscription).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(inscriptionService.update).toHaveBeenCalledWith(expect.objectContaining(inscription));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IInscription>();
      const inscription = { id: 22130 };
      vitest.spyOn(inscriptionFormService, 'getInscription').mockReturnValue({ id: null });
      vitest.spyOn(inscriptionService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inscription: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(inscription);
      saveSubject.complete();

      // THEN
      expect(inscriptionFormService.getInscription).toHaveBeenCalled();
      expect(inscriptionService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IInscription>();
      const inscription = { id: 22130 };
      vitest.spyOn(inscriptionService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inscription });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(inscriptionService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareClasse', () => {
      it('should forward to classeService', () => {
        const entity = { id: 23082 };
        const entity2 = { id: 4563 };
        vitest.spyOn(classeService, 'compareClasse');
        comp.compareClasse(entity, entity2);
        expect(classeService.compareClasse).toHaveBeenCalledWith(entity, entity2);
      });
    });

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
