import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEnseignant } from 'app/entities/enseignant/enseignant.model';
import { EnseignantService } from 'app/entities/enseignant/service/enseignant.service';
import { IMatiere } from 'app/entities/matiere/matiere.model';
import { MatiereService } from 'app/entities/matiere/service/matiere.service';
import { IClasse } from '../classe.model';
import { ClasseService } from '../service/classe.service';

import { ClasseFormService } from './classe-form.service';
import { ClasseUpdate } from './classe-update';

describe('Classe Management Update Component', () => {
  let comp: ClasseUpdate;
  let fixture: ComponentFixture<ClasseUpdate>;
  let activatedRoute: ActivatedRoute;
  let classeFormService: ClasseFormService;
  let classeService: ClasseService;
  let matiereService: MatiereService;
  let enseignantService: EnseignantService;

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

    fixture = TestBed.createComponent(ClasseUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    classeFormService = TestBed.inject(ClasseFormService);
    classeService = TestBed.inject(ClasseService);
    matiereService = TestBed.inject(MatiereService);
    enseignantService = TestBed.inject(EnseignantService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Matiere and Enseignant queries', () => {
      const classe: IClasse = { id: 23082 };
      classe.matieres = [{ id: 30656, nommatiere: 'Mathématiques', coefficient: 4, enseignantId: 28512 }];
      const matiereCollection: IMatiere[] = [{ id: 30656, nommatiere: 'Mathématiques', coefficient: 4 }];
      const enseignantCollection: IEnseignant[] = [{ id: 28512, prenom: 'Awa', nom: 'Diop', specialite: 'Mathématiques' }];
      vitest.spyOn(matiereService, 'query').mockReturnValue(of(new HttpResponse({ body: matiereCollection })));
      vitest.spyOn(enseignantService, 'query').mockReturnValue(of(new HttpResponse({ body: enseignantCollection })));

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(matiereService.query).toHaveBeenCalled();
      expect(enseignantService.query).toHaveBeenCalled();
      expect(comp.matieresSharedCollection()).toEqual(matiereCollection);
      expect(comp.enseignantsSharedCollection()).toEqual(enseignantCollection);
    });

    it('should update editForm and filter teachers by subject speciality', () => {
      const classe: IClasse = { id: 23082 };
      classe.matieres = [{ id: 30656, nommatiere: 'Mathématiques', coefficient: 4, enseignantId: 28512 }];
      const matiereCollection: IMatiere[] = [{ id: 30656, nommatiere: 'Mathématiques', coefficient: 4 }];
      const enseignantCollection: IEnseignant[] = [
        { id: 28512, prenom: 'Awa', nom: 'Diop', specialite: 'Mathematiques' },
        { id: 11242, prenom: 'Jean', nom: 'Dupont', specialite: 'Francais' },
      ];
      vitest.spyOn(matiereService, 'query').mockReturnValue(of(new HttpResponse({ body: matiereCollection })));
      vitest.spyOn(enseignantService, 'query').mockReturnValue(of(new HttpResponse({ body: enseignantCollection })));

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(comp.classe).toEqual(classe);
      expect(comp.editForm.controls.matiereIds.value).toEqual([30656]);
      expect(comp.editForm.controls.enseignants.value).toEqual({ 30656: 28512 });
      expect(comp.enseignantsPourMatiere(30656, { id: 30656, nommatiere: 'Mathématiques' })).toEqual([enseignantCollection[0]]);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IClasse>();
      const classe = { id: 4563 };
      vitest.spyOn(classeFormService, 'getClasse').mockReturnValue(classe);
      vitest.spyOn(classeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(classe);
      saveSubject.complete();

      // THEN
      expect(classeFormService.getClasse).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(classeService.update).toHaveBeenCalledWith(expect.objectContaining(classe));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IClasse>();
      const classe = { id: 4563 };
      vitest.spyOn(classeFormService, 'getClasse').mockReturnValue({ id: null });
      vitest.spyOn(classeService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ classe: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(classe);
      saveSubject.complete();

      // THEN
      expect(classeFormService.getClasse).toHaveBeenCalled();
      expect(classeService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IClasse>();
      const classe = { id: 4563 };
      vitest.spyOn(classeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(classeService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
