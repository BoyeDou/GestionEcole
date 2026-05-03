import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAnneeScolaire, NewAnneeScolaire } from '../annee-scolaire.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAnneeScolaire for edit and NewAnneeScolaireFormGroupInput for create.
 */
type AnneeScolaireFormGroupInput = IAnneeScolaire | PartialWithRequiredKeyOf<NewAnneeScolaire>;

type AnneeScolaireFormDefaults = Pick<NewAnneeScolaire, 'id'>;

type AnneeScolaireFormGroupContent = {
  id: FormControl<IAnneeScolaire['id'] | NewAnneeScolaire['id']>;
  datedebut: FormControl<IAnneeScolaire['datedebut']>;
  datefin: FormControl<IAnneeScolaire['datefin']>;
  libelle: FormControl<IAnneeScolaire['libelle']>;
  bulletin: FormControl<IAnneeScolaire['bulletin']>;
  paiement: FormControl<IAnneeScolaire['paiement']>;
  absence: FormControl<IAnneeScolaire['absence']>;
};

export type AnneeScolaireFormGroup = FormGroup<AnneeScolaireFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AnneeScolaireFormService {
  createAnneeScolaireFormGroup(anneeScolaire?: AnneeScolaireFormGroupInput): AnneeScolaireFormGroup {
    const anneeScolaireRawValue = {
      ...this.getFormDefaults(),
      ...(anneeScolaire ?? { id: null }),
    };
    return new FormGroup<AnneeScolaireFormGroupContent>({
      id: new FormControl(
        { value: anneeScolaireRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      datedebut: new FormControl(anneeScolaireRawValue.datedebut, {
        validators: [Validators.required],
      }),
      datefin: new FormControl(anneeScolaireRawValue.datefin, {
        validators: [Validators.required],
      }),
      libelle: new FormControl(anneeScolaireRawValue.libelle),
      bulletin: new FormControl(anneeScolaireRawValue.bulletin),
      paiement: new FormControl(anneeScolaireRawValue.paiement),
      absence: new FormControl(anneeScolaireRawValue.absence),
    });
  }

  getAnneeScolaire(form: AnneeScolaireFormGroup): IAnneeScolaire | NewAnneeScolaire {
    return form.getRawValue() as IAnneeScolaire | NewAnneeScolaire;
  }

  resetForm(form: AnneeScolaireFormGroup, anneeScolaire: AnneeScolaireFormGroupInput): void {
    const anneeScolaireRawValue = { ...this.getFormDefaults(), ...anneeScolaire };
    form.reset({
      ...anneeScolaireRawValue,
      id: { value: anneeScolaireRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AnneeScolaireFormDefaults {
    return {
      id: null,
    };
  }
}
