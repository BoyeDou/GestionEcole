import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IBulletin, NewBulletin } from '../bulletin.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IBulletin for edit and NewBulletinFormGroupInput for create.
 */
type BulletinFormGroupInput = IBulletin | PartialWithRequiredKeyOf<NewBulletin>;

type BulletinFormDefaults = Pick<NewBulletin, 'id'>;

type BulletinFormGroupContent = {
  id: FormControl<IBulletin['id'] | NewBulletin['id']>;
  semestre: FormControl<IBulletin['semestre']>;
  moyenne: FormControl<IBulletin['moyenne']>;
  rang: FormControl<IBulletin['rang']>;
  appreciation: FormControl<IBulletin['appreciation']>;
  eleve: FormControl<IBulletin['eleve']>;
};

export type BulletinFormGroup = FormGroup<BulletinFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class BulletinFormService {
  createBulletinFormGroup(bulletin?: BulletinFormGroupInput): BulletinFormGroup {
    const bulletinRawValue = {
      ...this.getFormDefaults(),
      ...(bulletin ?? { id: null }),
    };
    return new FormGroup<BulletinFormGroupContent>({
      id: new FormControl(
        { value: bulletinRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      semestre: new FormControl(bulletinRawValue.semestre),
      moyenne: new FormControl(bulletinRawValue.moyenne),
      rang: new FormControl(bulletinRawValue.rang),
      appreciation: new FormControl(bulletinRawValue.appreciation),
      eleve: new FormControl(bulletinRawValue.eleve),
    });
  }

  getBulletin(form: BulletinFormGroup): IBulletin | NewBulletin {
    return form.getRawValue() as IBulletin | NewBulletin;
  }

  resetForm(form: BulletinFormGroup, bulletin: BulletinFormGroupInput): void {
    const bulletinRawValue = { ...this.getFormDefaults(), ...bulletin };
    form.reset({
      ...bulletinRawValue,
      id: { value: bulletinRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): BulletinFormDefaults {
    return {
      id: null,
    };
  }
}
