import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IEleve } from 'app/entities/eleve/eleve.model';
import { EleveService } from 'app/entities/eleve/service/eleve.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAbsence } from '../absence.model';
import { AbsenceService } from '../service/absence.service';

import { AbsenceFormGroup, AbsenceFormService } from './absence-form.service';

@Component({
  selector: 'jhi-absence-update',
  templateUrl: './absence-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class AbsenceUpdate implements OnInit {
  readonly isSaving = signal(false);
  absence: IAbsence | null = null;

  elevesSharedCollection = signal<IEleve[]>([]);

  protected absenceService = inject(AbsenceService);
  protected absenceFormService = inject(AbsenceFormService);
  protected eleveService = inject(EleveService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AbsenceFormGroup = this.absenceFormService.createAbsenceFormGroup();

  compareEleve = (o1: IEleve | null, o2: IEleve | null): boolean => this.eleveService.compareEleve(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ absence }) => {
      this.absence = absence;
      if (absence) {
        this.updateForm(absence);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const absence = this.absenceFormService.getAbsence(this.editForm);
    if (absence.id === null) {
      this.subscribeToSaveResponse(this.absenceService.create(absence));
    } else {
      this.subscribeToSaveResponse(this.absenceService.update(absence));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAbsence | null>): void {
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

  protected updateForm(absence: IAbsence): void {
    this.absence = absence;
    this.absenceFormService.resetForm(this.editForm, absence);

    this.elevesSharedCollection.update(eleves => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, absence.eleve));
  }

  protected loadRelationshipsOptions(): void {
    this.eleveService
      .query()
      .pipe(map((res: HttpResponse<IEleve[]>) => res.body ?? []))
      .pipe(map((eleves: IEleve[]) => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, this.absence?.eleve)))
      .subscribe((eleves: IEleve[]) => this.elevesSharedCollection.set(eleves));
  }
}
