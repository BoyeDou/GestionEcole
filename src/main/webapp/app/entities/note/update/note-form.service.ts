import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { INote, NewNote } from '../note.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts INote for edit and NewNoteFormGroupInput for create.
 */
type NoteFormGroupInput = INote | PartialWithRequiredKeyOf<NewNote>;

type NoteFormDefaults = Pick<NewNote, 'id'>;

type NoteFormGroupContent = {
  id: FormControl<INote['id'] | NewNote['id']>;
  valeur: FormControl<INote['valeur']>;
  typenote: FormControl<INote['typenote']>;
  datenote: FormControl<INote['datenote']>;
  semestre: FormControl<INote['semestre']>;
  eleve: FormControl<INote['eleve']>;
  matiere: FormControl<INote['matiere']>;
};

export type NoteFormGroup = FormGroup<NoteFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class NoteFormService {
  createNoteFormGroup(note?: NoteFormGroupInput): NoteFormGroup {
    const noteRawValue = {
      ...this.getFormDefaults(),
      ...(note ?? { id: null }),
    };
    return new FormGroup<NoteFormGroupContent>({
      id: new FormControl(
        { value: noteRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      valeur: new FormControl(noteRawValue.valeur, {
        validators: [Validators.required, Validators.min(0), Validators.max(20)],
      }),
      typenote: new FormControl(noteRawValue.typenote),
      datenote: new FormControl(noteRawValue.datenote),
      semestre: new FormControl(noteRawValue.semestre),
      eleve: new FormControl(noteRawValue.eleve),
      matiere: new FormControl(noteRawValue.matiere, { validators: [Validators.required] }),
    });
  }

  getNote(form: NoteFormGroup): INote | NewNote {
    return form.getRawValue() as INote | NewNote;
  }

  resetForm(form: NoteFormGroup, note: NoteFormGroupInput): void {
    const noteRawValue = { ...this.getFormDefaults(), ...note };
    form.reset({
      ...noteRawValue,
      id: { value: noteRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): NoteFormDefaults {
    return {
      id: null,
    };
  }
}
