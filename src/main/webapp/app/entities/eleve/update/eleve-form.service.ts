import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEleve, NewEleve } from '../eleve.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEleve for edit and NewEleveFormGroupInput for create.
 */
type EleveFormGroupInput = IEleve | PartialWithRequiredKeyOf<NewEleve>;

type EleveFormDefaults = Pick<NewEleve, 'id'>;

type EleveFormGroupContent = {
  id: FormControl<IEleve['id'] | NewEleve['id']>;
  matricule: FormControl<IEleve['matricule']>;
  prenom: FormControl<IEleve['prenom']>;
  nom: FormControl<IEleve['nom']>;
  sexe: FormControl<IEleve['sexe']>;
  datnaiss: FormControl<IEleve['datnaiss']>;
  adresse: FormControl<IEleve['adresse']>;
  parentId: FormControl<number | null>;
};

export type EleveFormGroup = FormGroup<EleveFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EleveFormService {
  createEleveFormGroup(eleve?: EleveFormGroupInput): EleveFormGroup {
    const eleveRawValue = {
      ...this.getFormDefaults(),
      ...(eleve ?? { id: null }),
      parentId: (eleve as IEleve | undefined)?.parent?.id ?? null,
    };
    return new FormGroup<EleveFormGroupContent>({
      id: new FormControl(
        { value: eleveRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      matricule: new FormControl({ value: eleveRawValue.matricule, disabled: true }),
      prenom: new FormControl(eleveRawValue.prenom, {
        validators: [Validators.required],
      }),
      nom: new FormControl(eleveRawValue.nom, {
        validators: [Validators.required],
      }),
      sexe: new FormControl(eleveRawValue.sexe),
      datnaiss: new FormControl(eleveRawValue.datnaiss, {
        validators: [Validators.required],
      }),
      adresse: new FormControl(eleveRawValue.adresse),
      parentId: new FormControl<number | null>(eleveRawValue.parentId),
    });
  }

  getEleve(form: EleveFormGroup): IEleve | NewEleve {
    const { parentId, ...values } = form.getRawValue();
    return { ...values, parent: parentId === null ? null : { id: parentId } } as IEleve | NewEleve;
  }

  resetForm(form: EleveFormGroup, eleve: EleveFormGroupInput): void {
    const eleveRawValue = { ...this.getFormDefaults(), ...eleve };
    form.reset({
      ...eleveRawValue,
      id: { value: eleveRawValue.id, disabled: true },
      matricule: { value: eleveRawValue.matricule, disabled: true },
      parentId: (eleve as IEleve).parent?.id ?? null,
    });
  }

  private getFormDefaults(): EleveFormDefaults {
    return {
      id: null,
    };
  }
}
