import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEnseignant, NewEnseignant } from '../enseignant.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEnseignant for edit and NewEnseignantFormGroupInput for create.
 */
type EnseignantFormGroupInput = IEnseignant | PartialWithRequiredKeyOf<NewEnseignant>;

type EnseignantFormDefaults = Pick<NewEnseignant, 'id'>;

type EnseignantFormGroupContent = {
  id: FormControl<IEnseignant['id'] | NewEnseignant['id']>;
  matricule: FormControl<IEnseignant['matricule']>;
  prenom: FormControl<IEnseignant['prenom']>;
  nom: FormControl<IEnseignant['nom']>;
  datnaiss: FormControl<IEnseignant['datnaiss']>;
  cin: FormControl<IEnseignant['cin']>;
  specialite: FormControl<IEnseignant['specialite']>;
};

export type EnseignantFormGroup = FormGroup<EnseignantFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EnseignantFormService {
  createEnseignantFormGroup(enseignant?: EnseignantFormGroupInput): EnseignantFormGroup {
    const enseignantRawValue = {
      ...this.getFormDefaults(),
      ...(enseignant ?? { id: null }),
    };
    return new FormGroup<EnseignantFormGroupContent>({
      id: new FormControl(
        { value: enseignantRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      matricule: new FormControl({ value: enseignantRawValue.matricule, disabled: true }),
      prenom: new FormControl(enseignantRawValue.prenom, {
        validators: [Validators.required],
      }),
      nom: new FormControl(enseignantRawValue.nom, {
        validators: [Validators.required],
      }),
      datnaiss: new FormControl(enseignantRawValue.datnaiss, {
        validators: [Validators.required],
      }),
      cin: new FormControl(enseignantRawValue.cin),
      specialite: new FormControl(enseignantRawValue.specialite),
    });
  }

  getEnseignant(form: EnseignantFormGroup): IEnseignant | NewEnseignant {
    return form.getRawValue() as IEnseignant | NewEnseignant;
  }

  resetForm(form: EnseignantFormGroup, enseignant: EnseignantFormGroupInput): void {
    const enseignantRawValue = { ...this.getFormDefaults(), ...enseignant };
    form.reset({
      ...enseignantRawValue,
      id: { value: enseignantRawValue.id, disabled: true },
      matricule: { value: enseignantRawValue.matricule, disabled: true },
    });
  }

  private getFormDefaults(): EnseignantFormDefaults {
    return {
      id: null,
    };
  }
}
