import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IUtilisateur, NewUtilisateur } from '../utilisateur.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUtilisateur for edit and NewUtilisateurFormGroupInput for create.
 */
type UtilisateurFormGroupInput = IUtilisateur | PartialWithRequiredKeyOf<NewUtilisateur>;

type UtilisateurFormDefaults = Pick<NewUtilisateur, 'id'>;

type UtilisateurFormGroupContent = {
  id: FormControl<IUtilisateur['id'] | NewUtilisateur['id']>;
  prenom: FormControl<IUtilisateur['prenom']>;
  nom: FormControl<IUtilisateur['nom']>;
  email: FormControl<IUtilisateur['email']>;
  telephone: FormControl<IUtilisateur['telephone']>;
  motdepasse: FormControl<IUtilisateur['motdepasse']>;
  role: FormControl<IUtilisateur['role']>;
};

export type UtilisateurFormGroup = FormGroup<UtilisateurFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UtilisateurFormService {
  createUtilisateurFormGroup(utilisateur?: UtilisateurFormGroupInput): UtilisateurFormGroup {
    const utilisateurRawValue = {
      ...this.getFormDefaults(),
      ...(utilisateur ?? { id: null }),
    };
    return new FormGroup<UtilisateurFormGroupContent>({
      id: new FormControl(
        { value: utilisateurRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      prenom: new FormControl(utilisateurRawValue.prenom, {
        validators: [Validators.required],
      }),
      nom: new FormControl(utilisateurRawValue.nom, {
        validators: [Validators.required],
      }),
      email: new FormControl(utilisateurRawValue.email, {
        validators: [Validators.required],
      }),
      telephone: new FormControl(utilisateurRawValue.telephone),
      motdepasse: new FormControl(utilisateurRawValue.motdepasse, {
        validators: utilisateurRawValue.id ? [] : [Validators.required],
      }),
      role: new FormControl(utilisateurRawValue.role),
    });
  }

  getUtilisateur(form: UtilisateurFormGroup): IUtilisateur | NewUtilisateur {
    return form.getRawValue() as IUtilisateur | NewUtilisateur;
  }

  resetForm(form: UtilisateurFormGroup, utilisateur: UtilisateurFormGroupInput): void {
    const utilisateurRawValue = { ...this.getFormDefaults(), ...utilisateur };
    form.reset({
      ...utilisateurRawValue,
      id: { value: utilisateurRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): UtilisateurFormDefaults {
    return {
      id: null,
    };
  }
}
