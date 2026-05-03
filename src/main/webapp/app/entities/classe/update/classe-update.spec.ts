import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IInscription } from 'app/entities/inscription/inscription.model';
import { InscriptionService } from 'app/entities/inscription/service/inscription.service';
import { IMatiere } from 'app/entities/matiere/matiere.model';
import { MatiereService } from 'app/entities/matiere/service/matiere.service';
import { INote } from 'app/entities/note/note.model';
import { NoteService } from 'app/entities/note/service/note.service';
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
  let noteService: NoteService;
  let inscriptionService: InscriptionService;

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
    noteService = TestBed.inject(NoteService);
    inscriptionService = TestBed.inject(InscriptionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Matiere query and add missing value', () => {
      const classe: IClasse = { id: 23082 };
      const matiere: IMatiere = { id: 30656 };
      classe.matiere = matiere;

      const matiereCollection: IMatiere[] = [{ id: 30656 }];
      vitest.spyOn(matiereService, 'query').mockReturnValue(of(new HttpResponse({ body: matiereCollection })));
      const additionalMatieres = [matiere];
      const expectedCollection: IMatiere[] = [...additionalMatieres, ...matiereCollection];
      vitest.spyOn(matiereService, 'addMatiereToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(matiereService.query).toHaveBeenCalled();
      expect(matiereService.addMatiereToCollectionIfMissing).toHaveBeenCalledWith(
        matiereCollection,
        ...additionalMatieres.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.matieresSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Note query and add missing value', () => {
      const classe: IClasse = { id: 23082 };
      const note: INote = { id: 1015 };
      classe.note = note;

      const noteCollection: INote[] = [{ id: 1015 }];
      vitest.spyOn(noteService, 'query').mockReturnValue(of(new HttpResponse({ body: noteCollection })));
      const additionalNotes = [note];
      const expectedCollection: INote[] = [...additionalNotes, ...noteCollection];
      vitest.spyOn(noteService, 'addNoteToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(noteService.query).toHaveBeenCalled();
      expect(noteService.addNoteToCollectionIfMissing).toHaveBeenCalledWith(
        noteCollection,
        ...additionalNotes.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.notesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Inscription query and add missing value', () => {
      const classe: IClasse = { id: 23082 };
      const inscription: IInscription = { id: 22130 };
      classe.inscription = inscription;

      const inscriptionCollection: IInscription[] = [{ id: 22130 }];
      vitest.spyOn(inscriptionService, 'query').mockReturnValue(of(new HttpResponse({ body: inscriptionCollection })));
      const additionalInscriptions = [inscription];
      const expectedCollection: IInscription[] = [...additionalInscriptions, ...inscriptionCollection];
      vitest.spyOn(inscriptionService, 'addInscriptionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(inscriptionService.query).toHaveBeenCalled();
      expect(inscriptionService.addInscriptionToCollectionIfMissing).toHaveBeenCalledWith(
        inscriptionCollection,
        ...additionalInscriptions.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.inscriptionsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const classe: IClasse = { id: 23082 };
      const matiere: IMatiere = { id: 30656 };
      classe.matiere = matiere;
      const note: INote = { id: 1015 };
      classe.note = note;
      const inscription: IInscription = { id: 22130 };
      classe.inscription = inscription;

      activatedRoute.data = of({ classe });
      comp.ngOnInit();

      expect(comp.matieresSharedCollection()).toContainEqual(matiere);
      expect(comp.notesSharedCollection()).toContainEqual(note);
      expect(comp.inscriptionsSharedCollection()).toContainEqual(inscription);
      expect(comp.classe).toEqual(classe);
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

  describe('Compare relationships', () => {
    describe('compareMatiere', () => {
      it('should forward to matiereService', () => {
        const entity = { id: 30656 };
        const entity2 = { id: 4963 };
        vitest.spyOn(matiereService, 'compareMatiere');
        comp.compareMatiere(entity, entity2);
        expect(matiereService.compareMatiere).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareNote', () => {
      it('should forward to noteService', () => {
        const entity = { id: 1015 };
        const entity2 = { id: 14975 };
        vitest.spyOn(noteService, 'compareNote');
        comp.compareNote(entity, entity2);
        expect(noteService.compareNote).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareInscription', () => {
      it('should forward to inscriptionService', () => {
        const entity = { id: 22130 };
        const entity2 = { id: 30681 };
        vitest.spyOn(inscriptionService, 'compareInscription');
        comp.compareInscription(entity, entity2);
        expect(inscriptionService.compareInscription).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
