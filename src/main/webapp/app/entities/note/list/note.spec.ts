import { MockInstance, afterEach, beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed, inject } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faEye, faPencilAlt, faPlus, faSort, faSortDown, faSortUp, faSync, faTimes } from '@fortawesome/free-solid-svg-icons';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { Subject, of } from 'rxjs';

import { sampleWithRequiredData } from '../note.test-samples';
import { NoteService } from '../service/note.service';

import { Note } from './note';

vitest.useFakeTimers();

describe('Note Management Component', () => {
  let httpMock: HttpTestingController;
  let comp: Note;
  let fixture: ComponentFixture<Note>;
  let service: NoteService;
  let routerNavigateSpy: MockInstance;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            data: of({
              defaultSort: 'id,asc',
            }),
            queryParamMap: of(
              convertToParamMap({
                page: '1',
                size: '1',
                sort: 'id,desc',
              }),
            ),
            snapshot: {
              queryParams: {},
              queryParamMap: convertToParamMap({
                page: '1',
                size: '1',
                sort: 'id,desc',
              }),
            },
          },
        },
      ],
    });

    fixture = TestBed.createComponent(Note);
    comp = fixture.componentInstance;
    service = TestBed.inject(NoteService);
    routerNavigateSpy = vitest.spyOn(comp.router, 'navigate');

    const library = TestBed.inject(FaIconLibrary);
    library.addIcons(faEye, faPencilAlt, faPlus, faSort, faSortDown, faSortUp, faSync, faTimes);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    TestBed.resetTestingModule();
    httpMock.verify();
  });

  it('should call load all on init', async () => {
    // WHEN
    TestBed.tick();
    const req = httpMock.expectOne(request => request.method === 'GET' && request.url.includes('api/notes'));
    req.flush([{ id: 1015 }], { headers: { link: '<http://localhost/api/foo?page=1&size=20>; rel="next"' } });
    httpMock.expectOne(request => request.method === 'GET' && request.url.includes('api/classes')).flush([]);
    await vitest.runAllTimersAsync();

    // THEN
    expect(comp.isLoading()).toEqual(false);
    expect(comp.notes()[0]).toEqual(expect.objectContaining({ id: 1015 }));
  });

  describe('trackId', () => {
    it('should forward to noteService', () => {
      const entity = { id: 1015 };
      vitest.spyOn(service, 'getNoteIdentifier');
      const id = comp.trackId(entity);
      expect(service.getNoteIdentifier).toHaveBeenCalledWith(entity);
      expect(id).toBe(entity.id);
    });
  });

  it('should calculate the sort attribute for a non-id attribute', () => {
    // WHEN
    comp.navigateToWithComponentValues({ predicate: 'non-existing-column', order: 'asc' });

    // THEN
    expect(routerNavigateSpy).toHaveBeenLastCalledWith(
      expect.anything(),
      expect.objectContaining({
        queryParams: expect.objectContaining({
          sort: ['non-existing-column,asc'],
        }),
      }),
    );
  });

  it('should calculate the sort attribute for an id', () => {
    // WHEN
    TestBed.tick();
    httpMock.match(request => request.method === 'GET' && request.url.includes('api/notes')).forEach(request => request.flush([]));
    httpMock.match(request => request.method === 'GET' && request.url.includes('api/classes')).forEach(request => request.flush([]));

    // THEN
    expect(service.notesParams()).toMatchObject(expect.objectContaining({ sort: ['id,desc'] }));
  });

  it('should group notes as devoir 1, devoir 2 and composition for the selected semester', () => {
    comp.classes.set([
      {
        id: 1,
        nomclasse: '6e A',
        eleves: [{ id: 10, matricule: 'E001', prenom: 'Awa', nom: 'Test' }],
        matieres: [{ id: 5, nommatiere: 'Maths', coefficient: 4 }],
      },
    ]);
    comp.notes.set([
      { id: 1, valeur: 17, typenote: 'Devoir', semestre: 1, eleve: { id: 10 }, matiere: { id: 5, nommatiere: 'Maths' } },
      { id: 2, valeur: 19, typenote: 'Devoir', semestre: 1, eleve: { id: 10 }, matiere: { id: 5, nommatiere: 'Maths' } },
      { id: 3, valeur: 20, typenote: 'Composition', semestre: 1, eleve: { id: 10 }, matiere: { id: 5, nommatiere: 'Maths' } },
      { id: 4, valeur: 8, typenote: 'Devoir', semestre: 2, eleve: { id: 10 }, matiere: { id: 5, nommatiere: 'Maths' } },
    ]);
    comp.selectedClasseId.set(1);
    comp.selectedMatiere.set('Maths');
    comp.selectedSemestre.set(1);

    const lignes = comp.lignesNotes();
    expect(lignes.length).toBe(1);
    expect(lignes[0].devoir1?.valeur).toBe(17);
    expect(lignes[0].devoir2?.valeur).toBe(19);
    expect(lignes[0].composition?.valeur).toBe(20);

    comp.selectedSemestre.set(2);
    expect(comp.lignesNotes()[0].devoir1?.valeur).toBe(8);
    expect(comp.lignesNotes()[0].devoir2).toBeNull();
  });

  describe('delete', () => {
    let ngbModal: NgbModal;
    let deleteModalMock: any;

    beforeEach(() => {
      deleteModalMock = { componentInstance: {}, closed: new Subject() };
      // NgbModal is not a singleton using TestBed.inject.
      // ngbModal = TestBed.inject(NgbModal);
      ngbModal = (comp as any).modalService;
      vitest.spyOn(ngbModal, 'open').mockReturnValue(deleteModalMock);
    });

    it('on confirm should call load', inject([], () => {
      // GIVEN
      vitest.spyOn(comp, 'load');

      // WHEN
      comp.delete(sampleWithRequiredData);
      deleteModalMock.closed.next('deleted');

      // THEN
      expect(ngbModal.open).toHaveBeenCalled();
      expect(comp.load).toHaveBeenCalled();
    }));

    it('on dismiss should call load', inject([], () => {
      // GIVEN
      vitest.spyOn(comp, 'load');

      // WHEN
      comp.delete(sampleWithRequiredData);
      deleteModalMock.closed.next();

      // THEN
      expect(ngbModal.open).toHaveBeenCalled();
      expect(comp.load).not.toHaveBeenCalled();
    }));
  });
});
