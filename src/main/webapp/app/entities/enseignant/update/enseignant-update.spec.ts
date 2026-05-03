import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UtilisateurService } from 'app/entities/utilisateur/service/utilisateur.service';
import { IUtilisateur } from 'app/entities/utilisateur/utilisateur.model';
import { IEnseignant } from '../enseignant.model';
import { EnseignantService } from '../service/enseignant.service';

import { EnseignantFormService } from './enseignant-form.service';
import { EnseignantUpdate } from './enseignant-update';

describe('Enseignant Management Update Component', () => {
  let comp: EnseignantUpdate;
  let fixture: ComponentFixture<EnseignantUpdate>;
  let activatedRoute: ActivatedRoute;
  let enseignantFormService: EnseignantFormService;
  let enseignantService: EnseignantService;
  let utilisateurService: UtilisateurService;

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

    fixture = TestBed.createComponent(EnseignantUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    enseignantFormService = TestBed.inject(EnseignantFormService);
    enseignantService = TestBed.inject(EnseignantService);
    utilisateurService = TestBed.inject(UtilisateurService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Utilisateur query and add missing value', () => {
      const enseignant: IEnseignant = { id: 11242 };
      const utilisateur: IUtilisateur = { id: 2179 };
      enseignant.utilisateur = utilisateur;

      const utilisateurCollection: IUtilisateur[] = [{ id: 2179 }];
      vitest.spyOn(utilisateurService, 'query').mockReturnValue(of(new HttpResponse({ body: utilisateurCollection })));
      const additionalUtilisateurs = [utilisateur];
      const expectedCollection: IUtilisateur[] = [...additionalUtilisateurs, ...utilisateurCollection];
      vitest.spyOn(utilisateurService, 'addUtilisateurToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ enseignant });
      comp.ngOnInit();

      expect(utilisateurService.query).toHaveBeenCalled();
      expect(utilisateurService.addUtilisateurToCollectionIfMissing).toHaveBeenCalledWith(
        utilisateurCollection,
        ...additionalUtilisateurs.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.utilisateursSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const enseignant: IEnseignant = { id: 11242 };
      const utilisateur: IUtilisateur = { id: 2179 };
      enseignant.utilisateur = utilisateur;

      activatedRoute.data = of({ enseignant });
      comp.ngOnInit();

      expect(comp.utilisateursSharedCollection()).toContainEqual(utilisateur);
      expect(comp.enseignant).toEqual(enseignant);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEnseignant>();
      const enseignant = { id: 28512 };
      vitest.spyOn(enseignantFormService, 'getEnseignant').mockReturnValue(enseignant);
      vitest.spyOn(enseignantService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ enseignant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(enseignant);
      saveSubject.complete();

      // THEN
      expect(enseignantFormService.getEnseignant).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(enseignantService.update).toHaveBeenCalledWith(expect.objectContaining(enseignant));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEnseignant>();
      const enseignant = { id: 28512 };
      vitest.spyOn(enseignantFormService, 'getEnseignant').mockReturnValue({ id: null });
      vitest.spyOn(enseignantService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ enseignant: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(enseignant);
      saveSubject.complete();

      // THEN
      expect(enseignantFormService.getEnseignant).toHaveBeenCalled();
      expect(enseignantService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEnseignant>();
      const enseignant = { id: 28512 };
      vitest.spyOn(enseignantService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ enseignant });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(enseignantService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUtilisateur', () => {
      it('should forward to utilisateurService', () => {
        const entity = { id: 2179 };
        const entity2 = { id: 31928 };
        vitest.spyOn(utilisateurService, 'compareUtilisateur');
        comp.compareUtilisateur(entity, entity2);
        expect(utilisateurService.compareUtilisateur).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
