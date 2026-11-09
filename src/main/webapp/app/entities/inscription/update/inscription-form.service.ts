import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IInscription, NewInscription } from '../inscription.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IInscription for edit and NewInscriptionFormGroupInput for create.
 */
type InscriptionFormGroupInput = IInscription | PartialWithRequiredKeyOf<NewInscription>;

type InscriptionFormDefaults = Pick<NewInscription, 'id'>;

type InscriptionFormGroupContent = {
  id: FormControl<IInscription['id'] | NewInscription['id']>;
  dateinscription: FormControl<IInscription['dateinscription']>;
  classe: FormControl<IInscription['classe']>;
  eleve: FormControl<IInscription['eleve']>;
};

export type InscriptionFormGroup = FormGroup<InscriptionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class InscriptionFormService {
  createInscriptionFormGroup(inscription?: InscriptionFormGroupInput): InscriptionFormGroup {
    const inscriptionRawValue = {
      ...this.getFormDefaults(),
      ...(inscription ?? { id: null }),
    };
    return new FormGroup<InscriptionFormGroupContent>({
      id: new FormControl(
        { value: inscriptionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      dateinscription: new FormControl(inscriptionRawValue.dateinscription, {
        validators: [Validators.required],
      }),
      classe: new FormControl(inscriptionRawValue.classe),
      eleve: new FormControl(inscriptionRawValue.eleve),
    });
  }

  getInscription(form: InscriptionFormGroup): IInscription | NewInscription {
    return form.getRawValue() as IInscription | NewInscription;
  }

  resetForm(form: InscriptionFormGroup, inscription: InscriptionFormGroupInput): void {
    const inscriptionRawValue = { ...this.getFormDefaults(), ...inscription };
    form.reset({
      ...inscriptionRawValue,
      id: { value: inscriptionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): InscriptionFormDefaults {
    return {
      id: null,
    };
  }
}
