import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IClasse, NewClasse } from '../classe.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IClasse for edit and NewClasseFormGroupInput for create.
 */
type ClasseFormGroupInput = IClasse | PartialWithRequiredKeyOf<NewClasse>;

type ClasseFormDefaults = Pick<NewClasse, 'id'>;

type ClasseFormGroupContent = {
  id: FormControl<IClasse['id'] | NewClasse['id']>;
  nomclasse: FormControl<IClasse['nomclasse']>;
  niveau: FormControl<IClasse['niveau']>;
  matiere: FormControl<IClasse['matiere']>;
  note: FormControl<IClasse['note']>;
  inscription: FormControl<IClasse['inscription']>;
};

export type ClasseFormGroup = FormGroup<ClasseFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ClasseFormService {
  createClasseFormGroup(classe?: ClasseFormGroupInput): ClasseFormGroup {
    const classeRawValue = {
      ...this.getFormDefaults(),
      ...(classe ?? { id: null }),
    };
    return new FormGroup<ClasseFormGroupContent>({
      id: new FormControl(
        { value: classeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nomclasse: new FormControl(classeRawValue.nomclasse, {
        validators: [Validators.required],
      }),
      niveau: new FormControl(classeRawValue.niveau),
      matiere: new FormControl(classeRawValue.matiere),
      note: new FormControl(classeRawValue.note),
      inscription: new FormControl(classeRawValue.inscription),
    });
  }

  getClasse(form: ClasseFormGroup): IClasse | NewClasse {
    return form.getRawValue() as IClasse | NewClasse;
  }

  resetForm(form: ClasseFormGroup, classe: ClasseFormGroupInput): void {
    const classeRawValue = { ...this.getFormDefaults(), ...classe };
    form.reset({
      ...classeRawValue,
      id: { value: classeRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ClasseFormDefaults {
    return {
      id: null,
    };
  }
}
