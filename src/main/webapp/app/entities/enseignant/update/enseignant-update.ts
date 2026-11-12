import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IEnseignant } from '../enseignant.model';
import { EnseignantService } from '../service/enseignant.service';

import { EnseignantFormGroup, EnseignantFormService } from './enseignant-form.service';

@Component({
  selector: 'jhi-enseignant-update',
  templateUrl: './enseignant-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class EnseignantUpdate implements OnInit {
  readonly isSaving = signal(false);
  enseignant: IEnseignant | null = null;

  /** Empêche de sélectionner une date de naissance dans le futur. */
  readonly maxDate = {
    year: new Date().getFullYear(),
    month: new Date().getMonth() + 1,
    day: new Date().getDate(),
  };

  /** Permet de remonter jusqu'à 100 ans en arrière dans la liste des années. */
  readonly minDate = {
    year: new Date().getFullYear() - 100,
    month: 1,
    day: 1,
  };

  protected enseignantService = inject(EnseignantService);
  protected enseignantFormService = inject(EnseignantFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EnseignantFormGroup = this.enseignantFormService.createEnseignantFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ enseignant }) => {
      this.enseignant = enseignant;
      if (enseignant) {
        this.updateForm(enseignant);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const enseignant = this.enseignantFormService.getEnseignant(this.editForm);
    if (enseignant.id === null) {
      this.subscribeToSaveResponse(this.enseignantService.create(enseignant));
    } else {
      this.subscribeToSaveResponse(this.enseignantService.update(enseignant));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEnseignant | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(enseignant: IEnseignant): void {
    this.enseignant = enseignant;
    this.enseignantFormService.resetForm(this.editForm, enseignant);
  }
}
