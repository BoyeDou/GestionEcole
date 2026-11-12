import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslateModule } from '@ngx-translate/core';
import dayjs from 'dayjs/esm';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { IEleve } from 'app/entities/eleve/eleve.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IFacture, IFacturesEleve, IPaiement } from '../paiement.model';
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

  readonly rechercheMatricule = new FormControl('', { nonNullable: true });
  readonly factures = signal<IFacture[]>([]);
  readonly eleveTrouve = signal<IFacturesEleve['eleve'] | null>(null);
  readonly rechercheError = signal(false);
  readonly rechercheEnCours = signal(false);

  protected paiementService = inject(PaiementService);
  protected paiementFormService = inject(PaiementFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: PaiementFormGroup = this.paiementFormService.createPaiementFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ paiement }) => {
      this.paiement = paiement;
      if (paiement) {
        this.updateForm(paiement);
        if (paiement.eleve?.matricule) {
          this.rechercheMatricule.setValue(paiement.eleve.matricule);
          this.rechercher();
        }
      } else {
        this.editForm.controls.datepaiement.setValue(dayjs());
        this.editForm.controls.modepaiement.setValue('Espèces');
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  rechercher(): void {
    const matricule = this.rechercheMatricule.value.trim();
    if (!matricule) {
      return;
    }
    this.rechercheEnCours.set(true);
    this.rechercheError.set(false);
    this.paiementService.factures(matricule).subscribe({
      next: result => {
        this.rechercheEnCours.set(false);
        this.eleveTrouve.set(result.eleve);
        this.factures.set(result.factures);
        this.editForm.controls.eleve.setValue({
          id: result.eleve.id,
          matricule: result.eleve.matricule,
          prenom: result.eleve.prenom,
          nom: result.eleve.nom,
        } as IEleve);
        const factureCourante = this.editForm.controls.facture.value;
        const selection = result.factures.find(facture => facture.code === factureCourante);
        if (selection) {
          this.editForm.controls.montant.setValue(selection.montant);
        } else if (this.paiement?.facture == null && this.paiement?.montant != null) {
          // Ancien paiement sans code de facture : on conserve son montant.
        } else {
          this.editForm.controls.facture.setValue(null);
          this.editForm.controls.montant.setValue(null);
        }
      },
      error: () => {
        this.rechercheEnCours.set(false);
        this.rechercheError.set(true);
        this.eleveTrouve.set(null);
        this.factures.set([]);
        this.editForm.controls.eleve.setValue(null);
      },
    });
  }

  onFactureChange(code: string): void {
    const facture = this.factures().find(item => item.code === code);
    if (!facture) {
      this.editForm.controls.facture.setValue(null);
      this.editForm.controls.montant.setValue(null);
      return;
    }
    this.editForm.controls.facture.setValue(facture.code);
    this.editForm.controls.montant.setValue(facture.montant);
  }

  factureSelection(): string | null {
    return this.editForm.controls.facture.value ?? null;
  }

  factureSelectionnee(): IFacture | null {
    const code = this.factureSelection();
    return code ? (this.factures().find(facture => facture.code === code) ?? null) : null;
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
  }
}
