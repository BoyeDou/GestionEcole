import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IMatiere } from '../matiere.model';
import { MatiereService } from '../service/matiere.service';

import { MatiereFormGroup, MatiereFormService } from './matiere-form.service';

@Component({
  selector: 'jhi-matiere-update',
  templateUrl: './matiere-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class MatiereUpdate implements OnInit {
  readonly isSaving = signal(false);
  matiere: IMatiere | null = null;

  protected matiereService = inject(MatiereService);
  protected matiereFormService = inject(MatiereFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: MatiereFormGroup = this.matiereFormService.createMatiereFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ matiere }) => {
      this.matiere = matiere;
      if (matiere) {
        this.updateForm(matiere);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const matiere = this.matiereFormService.getMatiere(this.editForm);
    if (matiere.id === null) {
      this.subscribeToSaveResponse(this.matiereService.create(matiere));
    } else {
      this.subscribeToSaveResponse(this.matiereService.update(matiere));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IMatiere | null>): void {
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

  protected updateForm(matiere: IMatiere): void {
    this.matiere = matiere;
    this.matiereFormService.resetForm(this.editForm, matiere);
  }
}
