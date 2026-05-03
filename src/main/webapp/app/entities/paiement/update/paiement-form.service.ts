import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IPaiement, NewPaiement } from '../paiement.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPaiement for edit and NewPaiementFormGroupInput for create.
 */
type PaiementFormGroupInput = IPaiement | PartialWithRequiredKeyOf<NewPaiement>;

type PaiementFormDefaults = Pick<NewPaiement, 'id'>;

type PaiementFormGroupContent = {
  id: FormControl<IPaiement['id'] | NewPaiement['id']>;
  montant: FormControl<IPaiement['montant']>;
  datepaiement: FormControl<IPaiement['datepaiement']>;
  modepaiement: FormControl<IPaiement['modepaiement']>;
  libelle: FormControl<IPaiement['libelle']>;
  eleve: FormControl<IPaiement['eleve']>;
};

export type PaiementFormGroup = FormGroup<PaiementFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PaiementFormService {
  createPaiementFormGroup(paiement?: PaiementFormGroupInput): PaiementFormGroup {
    const paiementRawValue = {
      ...this.getFormDefaults(),
      ...(paiement ?? { id: null }),
    };
    return new FormGroup<PaiementFormGroupContent>({
      id: new FormControl(
        { value: paiementRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      montant: new FormControl(paiementRawValue.montant, {
        validators: [Validators.required],
      }),
      datepaiement: new FormControl(paiementRawValue.datepaiement, {
        validators: [Validators.required],
      }),
      modepaiement: new FormControl(paiementRawValue.modepaiement),
      libelle: new FormControl(paiementRawValue.libelle),
      eleve: new FormControl(paiementRawValue.eleve),
    });
  }

  getPaiement(form: PaiementFormGroup): IPaiement | NewPaiement {
    return form.getRawValue() as IPaiement | NewPaiement;
  }

  resetForm(form: PaiementFormGroup, paiement: PaiementFormGroupInput): void {
    const paiementRawValue = { ...this.getFormDefaults(), ...paiement };
    form.reset({
      ...paiementRawValue,
      id: { value: paiementRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PaiementFormDefaults {
    return {
      id: null,
    };
  }
}
