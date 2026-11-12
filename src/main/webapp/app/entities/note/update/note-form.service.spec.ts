import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../note.test-samples';

import { NoteFormService } from './note-form.service';

describe('Note Form Service', () => {
  let service: NoteFormService;

  beforeEach(() => {
    service = TestBed.inject(NoteFormService);
  });

  describe('Service methods', () => {
    describe('createNoteFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createNoteFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            valeur: expect.any(Object),
            typenote: expect.any(Object),
            datenote: expect.any(Object),
            semestre: expect.any(Object),
            eleve: expect.any(Object),
            matiere: expect.any(Object),
          }),
        );
      });

      it('passing INote should create a new form with FormGroup', () => {
        const formGroup = service.createNoteFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            valeur: expect.any(Object),
            typenote: expect.any(Object),
            datenote: expect.any(Object),
            semestre: expect.any(Object),
            eleve: expect.any(Object),
            matiere: expect.any(Object),
          }),
        );
      });
    });

    describe('getNote', () => {
      it('should return NewNote for default Note initial value', () => {
        const formGroup = service.createNoteFormGroup(sampleWithNewData);

        const note = service.getNote(formGroup);

        expect(note).toMatchObject(sampleWithNewData);
      });

      it('should return NewNote for empty Note initial value', () => {
        const formGroup = service.createNoteFormGroup();

        const note = service.getNote(formGroup);

        expect(note).toMatchObject({});
      });

      it('should return INote', () => {
        const formGroup = service.createNoteFormGroup(sampleWithRequiredData);

        const note = service.getNote(formGroup);

        expect(note).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing INote should not enable id FormControl', () => {
        const formGroup = service.createNoteFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewNote should disable id FormControl', () => {
        const formGroup = service.createNoteFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
