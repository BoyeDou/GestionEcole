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
import { IParent } from 'app/entities/parent/parent.model';
import { ParentService } from 'app/entities/parent/service/parent.service';
import { IEleve } from '../eleve.model';
import { EleveService } from '../service/eleve.service';

import { EleveFormGroup, EleveFormService } from './eleve-form.service';

@Component({
  selector: 'jhi-eleve-update',
  templateUrl: './eleve-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class EleveUpdate implements OnInit {
  readonly isSaving = signal(false);
  eleve: IEleve | null = null;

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

  readonly parents = signal<IParent[]>([]);

  protected eleveService = inject(EleveService);
  protected eleveFormService = inject(EleveFormService);
  protected activatedRoute = inject(ActivatedRoute);
  private readonly parentService = inject(ParentService);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EleveFormGroup = this.eleveFormService.createEleveFormGroup();

  ngOnInit(): void {
    this.parentService.query().subscribe({
      next: parents => this.parents.set(parents),
    });
    this.activatedRoute.data.subscribe(({ eleve }) => {
      this.eleve = eleve;
      if (eleve) {
        this.updateForm(eleve);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const eleve = this.eleveFormService.getEleve(this.editForm);
    if (eleve.id === null) {
      this.subscribeToSaveResponse(this.eleveService.create(eleve));
    } else {
      this.subscribeToSaveResponse(this.eleveService.update(eleve));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEleve | null>): void {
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

  protected updateForm(eleve: IEleve): void {
    this.eleve = eleve;
    this.eleveFormService.resetForm(this.editForm, eleve);
  }
}
