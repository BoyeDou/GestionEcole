import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ClasseFormValue, ClassePayload, IClasse } from '../classe.model';

type ClasseFormGroupInput = IClasse | (Partial<ClassePayload> & { id: number | null });

type ClasseFormGroupContent = {
  id: FormControl<number | null>;
  nomclasse: FormControl<string | null>;
  matiereIds: FormControl<number[]>;
};

export type ClasseFormGroup = FormGroup<ClasseFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ClasseFormService {
  createClasseFormGroup(classe?: ClasseFormGroupInput): ClasseFormGroup {
    return new FormGroup<ClasseFormGroupContent>({
      id: new FormControl({ value: classe?.id ?? null, disabled: true }, { nonNullable: true, validators: [Validators.required] }),
      nomclasse: new FormControl(classe?.nomclasse ?? null, { validators: [Validators.required] }),
      matiereIds: new FormControl(this.matiereIds(classe), { nonNullable: true }),
    });
  }

  getClasse(form: ClasseFormGroup): ClasseFormValue {
    const value = form.getRawValue();
    return {
      id: value.id,
      nomclasse: value.nomclasse,
      matiereIds: value.matiereIds,
    };
  }

  resetForm(form: ClasseFormGroup, classe: ClasseFormGroupInput): void {
    form.reset({
      id: { value: classe.id, disabled: true },
      nomclasse: classe.nomclasse ?? null,
      matiereIds: this.matiereIds(classe),
    });
  }

  private matiereIds(classe?: ClasseFormGroupInput | null): number[] {
    if (!classe || !('matieres' in classe) || !classe.matieres) {
      return [];
    }
    return classe.matieres.map(matiere => matiere.id).filter((id): id is number => id !== undefined);
  }
}
