import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IAbsence } from 'app/entities/absence/absence.model';
import { AbsenceService } from 'app/entities/absence/service/absence.service';
import { IBulletin } from 'app/entities/bulletin/bulletin.model';
import { BulletinService } from 'app/entities/bulletin/service/bulletin.service';
import { IPaiement } from 'app/entities/paiement/paiement.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IAnneeScolaire } from '../annee-scolaire.model';
import { AnneeScolaireService } from '../service/annee-scolaire.service';

import { AnneeScolaireFormGroup, AnneeScolaireFormService } from './annee-scolaire-form.service';
import { PaiementService } from 'app/entities/paiement/service/paiement.service';

@Component({
  selector: 'jhi-annee-scolaire-update',
  templateUrl: './annee-scolaire-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class AnneeScolaireUpdate implements OnInit {
  readonly isSaving = signal(false);
  anneeScolaire: IAnneeScolaire | null = null;

  bulletinsSharedCollection = signal<IBulletin[]>([]);
  paiementsSharedCollection = signal<IPaiement[]>([]);
  absencesSharedCollection = signal<IAbsence[]>([]);

  protected anneeScolaireService = inject(AnneeScolaireService);
  protected anneeScolaireFormService = inject(AnneeScolaireFormService);
  protected bulletinService = inject(BulletinService);
  protected paiementService = inject(PaiementService);
  protected absenceService = inject(AbsenceService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AnneeScolaireFormGroup = this.anneeScolaireFormService.createAnneeScolaireFormGroup();

  compareBulletin = (o1: IBulletin | null, o2: IBulletin | null): boolean => this.bulletinService.compareBulletin(o1, o2);

  comparePaiement = (o1: IPaiement | null, o2: IPaiement | null): boolean => this.paiementService.comparePaiement(o1, o2);

  compareAbsence = (o1: IAbsence | null, o2: IAbsence | null): boolean => this.absenceService.compareAbsence(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ anneeScolaire }) => {
      this.anneeScolaire = anneeScolaire;
      if (anneeScolaire) {
        this.updateForm(anneeScolaire);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const anneeScolaire = this.anneeScolaireFormService.getAnneeScolaire(this.editForm);
    if (anneeScolaire.id === null) {
      this.subscribeToSaveResponse(this.anneeScolaireService.create(anneeScolaire));
    } else {
      this.subscribeToSaveResponse(this.anneeScolaireService.update(anneeScolaire));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAnneeScolaire | null>): void {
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

  protected updateForm(anneeScolaire: IAnneeScolaire): void {
    this.anneeScolaire = anneeScolaire;
    this.anneeScolaireFormService.resetForm(this.editForm, anneeScolaire);

    this.bulletinsSharedCollection.update(bulletins =>
      this.bulletinService.addBulletinToCollectionIfMissing<IBulletin>(bulletins, anneeScolaire.bulletin),
    );
    this.paiementsSharedCollection.update(paiements =>
      this.paiementService.addPaiementToCollectionIfMissing<IPaiement>(paiements, anneeScolaire.paiement),
    );
    this.absencesSharedCollection.update(absences =>
      this.absenceService.addAbsenceToCollectionIfMissing<IAbsence>(absences, anneeScolaire.absence),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.bulletinService
      .query()
      .pipe(map((res: HttpResponse<IBulletin[]>) => res.body ?? []))
      .pipe(
        map((bulletins: IBulletin[]) =>
          this.bulletinService.addBulletinToCollectionIfMissing<IBulletin>(bulletins, this.anneeScolaire?.bulletin),
        ),
      )
      .subscribe((bulletins: IBulletin[]) => this.bulletinsSharedCollection.set(bulletins));

    this.paiementService
      .query()
      .pipe(map((res: HttpResponse<IPaiement[]>) => res.body ?? []))
      .pipe(
        map((paiements: IPaiement[]) =>
          this.paiementService.addPaiementToCollectionIfMissing<IPaiement>(paiements, this.anneeScolaire?.paiement),
        ),
      )
      .subscribe((paiements: IPaiement[]) => this.paiementsSharedCollection.set(paiements));

    this.absenceService
      .query()
      .pipe(map((res: HttpResponse<IAbsence[]>) => res.body ?? []))
      .pipe(
        map((absences: IAbsence[]) => this.absenceService.addAbsenceToCollectionIfMissing<IAbsence>(absences, this.anneeScolaire?.absence)),
      )
      .subscribe((absences: IAbsence[]) => this.absencesSharedCollection.set(absences));
  }
}
