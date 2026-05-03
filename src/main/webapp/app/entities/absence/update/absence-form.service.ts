import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAbsence, NewAbsence } from '../absence.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAbsence for edit and NewAbsenceFormGroupInput for create.
 */
type AbsenceFormGroupInput = IAbsence | PartialWithRequiredKeyOf<NewAbsence>;

type AbsenceFormDefaults = Pick<NewAbsence, 'id'>;

type AbsenceFormGroupContent = {
  id: FormControl<IAbsence['id'] | NewAbsence['id']>;
  dateabsence: FormControl<IAbsence['dateabsence']>;
  motif: FormControl<IAbsence['motif']>;
  nbrheures: FormControl<IAbsence['nbrheures']>;
  eleve: FormControl<IAbsence['eleve']>;
};

export type AbsenceFormGroup = FormGroup<AbsenceFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AbsenceFormService {
  createAbsenceFormGroup(absence?: AbsenceFormGroupInput): AbsenceFormGroup {
    const absenceRawValue = {
      ...this.getFormDefaults(),
      ...(absence ?? { id: null }),
    };
    return new FormGroup<AbsenceFormGroupContent>({
      id: new FormControl(
        { value: absenceRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      dateabsence: new FormControl(absenceRawValue.dateabsence, {
        validators: [Validators.required],
      }),
      motif: new FormControl(absenceRawValue.motif),
      nbrheures: new FormControl(absenceRawValue.nbrheures),
      eleve: new FormControl(absenceRawValue.eleve),
    });
  }

  getAbsence(form: AbsenceFormGroup): IAbsence | NewAbsence {
    return form.getRawValue() as IAbsence | NewAbsence;
  }

  resetForm(form: AbsenceFormGroup, absence: AbsenceFormGroupInput): void {
    const absenceRawValue = { ...this.getFormDefaults(), ...absence };
    form.reset({
      ...absenceRawValue,
      id: { value: absenceRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AbsenceFormDefaults {
    return {
      id: null,
    };
  }
}
