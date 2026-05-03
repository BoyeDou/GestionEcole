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
import { IPaiement } from '../paiement.model';
import { PaiementService } from '../service/paiement.service';

import { PaiementFormGroup, PaiementFormService } from './paiement-form.service';

@Component({
  selector: 'jhi-paiement-update',
  templateUrl: './paiement-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class PaiementUpdate implements OnInit {
  readonly isSaving = signal(false);
  paiement: IPaiement | null = null;

  elevesSharedCollection = signal<IEleve[]>([]);

  protected paiementService = inject(PaiementService);
  protected paiementFormService = inject(PaiementFormService);
  protected eleveService = inject(EleveService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: PaiementFormGroup = this.paiementFormService.createPaiementFormGroup();

  compareEleve = (o1: IEleve | null, o2: IEleve | null): boolean => this.eleveService.compareEleve(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ paiement }) => {
      this.paiement = paiement;
      if (paiement) {
        this.updateForm(paiement);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const paiement = this.paiementFormService.getPaiement(this.editForm);
    if (paiement.id === null) {
      this.subscribeToSaveResponse(this.paiementService.create(paiement));
    } else {
      this.subscribeToSaveResponse(this.paiementService.update(paiement));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IPaiement | null>): void {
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

  protected updateForm(paiement: IPaiement): void {
    this.paiement = paiement;
    this.paiementFormService.resetForm(this.editForm, paiement);

    this.elevesSharedCollection.update(eleves => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, paiement.eleve));
  }

  protected loadRelationshipsOptions(): void {
    this.eleveService
      .query()
      .pipe(map((res: HttpResponse<IEleve[]>) => res.body ?? []))
      .pipe(map((eleves: IEleve[]) => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, this.paiement?.eleve)))
      .subscribe((eleves: IEleve[]) => this.elevesSharedCollection.set(eleves));
  }
}
