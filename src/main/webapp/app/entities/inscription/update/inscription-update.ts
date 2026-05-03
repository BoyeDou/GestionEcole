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
import { IInscription } from '../inscription.model';
import { InscriptionService } from '../service/inscription.service';

import { InscriptionFormGroup, InscriptionFormService } from './inscription-form.service';

@Component({
  selector: 'jhi-inscription-update',
  templateUrl: './inscription-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class InscriptionUpdate implements OnInit {
  readonly isSaving = signal(false);
  inscription: IInscription | null = null;

  elevesSharedCollection = signal<IEleve[]>([]);

  protected inscriptionService = inject(InscriptionService);
  protected inscriptionFormService = inject(InscriptionFormService);
  protected eleveService = inject(EleveService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: InscriptionFormGroup = this.inscriptionFormService.createInscriptionFormGroup();

  compareEleve = (o1: IEleve | null, o2: IEleve | null): boolean => this.eleveService.compareEleve(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ inscription }) => {
      this.inscription = inscription;
      if (inscription) {
        this.updateForm(inscription);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const inscription = this.inscriptionFormService.getInscription(this.editForm);
    if (inscription.id === null) {
      this.subscribeToSaveResponse(this.inscriptionService.create(inscription));
    } else {
      this.subscribeToSaveResponse(this.inscriptionService.update(inscription));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IInscription | null>): void {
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

  protected updateForm(inscription: IInscription): void {
    this.inscription = inscription;
    this.inscriptionFormService.resetForm(this.editForm, inscription);

    this.elevesSharedCollection.update(eleves => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, inscription.eleve));
  }

  protected loadRelationshipsOptions(): void {
    this.eleveService
      .query()
      .pipe(map((res: HttpResponse<IEleve[]>) => res.body ?? []))
      .pipe(map((eleves: IEleve[]) => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, this.inscription?.eleve)))
      .subscribe((eleves: IEleve[]) => this.elevesSharedCollection.set(eleves));
  }
}
