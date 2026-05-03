import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IEnseignant } from 'app/entities/enseignant/enseignant.model';
import { EnseignantService } from 'app/entities/enseignant/service/enseignant.service';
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

  enseignantsSharedCollection = signal<IEnseignant[]>([]);

  protected matiereService = inject(MatiereService);
  protected matiereFormService = inject(MatiereFormService);
  protected enseignantService = inject(EnseignantService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: MatiereFormGroup = this.matiereFormService.createMatiereFormGroup();

  compareEnseignant = (o1: IEnseignant | null, o2: IEnseignant | null): boolean => this.enseignantService.compareEnseignant(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ matiere }) => {
      this.matiere = matiere;
      if (matiere) {
        this.updateForm(matiere);
      }

      this.loadRelationshipsOptions();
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

    this.enseignantsSharedCollection.update(enseignants =>
      this.enseignantService.addEnseignantToCollectionIfMissing<IEnseignant>(enseignants, matiere.enseignant),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.enseignantService
      .query()
      .pipe(map((res: HttpResponse<IEnseignant[]>) => res.body ?? []))
      .pipe(
        map((enseignants: IEnseignant[]) =>
          this.enseignantService.addEnseignantToCollectionIfMissing<IEnseignant>(enseignants, this.matiere?.enseignant),
        ),
      )
      .subscribe((enseignants: IEnseignant[]) => this.enseignantsSharedCollection.set(enseignants));
  }
}
