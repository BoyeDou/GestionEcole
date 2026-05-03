import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IEleve } from 'app/entities/eleve/eleve.model';
import { EleveService } from 'app/entities/eleve/service/eleve.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IBulletin } from '../bulletin.model';
import { BulletinService } from '../service/bulletin.service';

import { BulletinFormGroup, BulletinFormService } from './bulletin-form.service';

@Component({
  selector: 'jhi-bulletin-update',
  templateUrl: './bulletin-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class BulletinUpdate implements OnInit {
  readonly isSaving = signal(false);
  bulletin: IBulletin | null = null;

  elevesSharedCollection = signal<IEleve[]>([]);

  protected bulletinService = inject(BulletinService);
  protected bulletinFormService = inject(BulletinFormService);
  protected eleveService = inject(EleveService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: BulletinFormGroup = this.bulletinFormService.createBulletinFormGroup();

  compareEleve = (o1: IEleve | null, o2: IEleve | null): boolean => this.eleveService.compareEleve(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ bulletin }) => {
      this.bulletin = bulletin;
      if (bulletin) {
        this.updateForm(bulletin);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const bulletin = this.bulletinFormService.getBulletin(this.editForm);
    if (bulletin.id === null) {
      this.subscribeToSaveResponse(this.bulletinService.create(bulletin));
    } else {
      this.subscribeToSaveResponse(this.bulletinService.update(bulletin));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IBulletin | null>): void {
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

  protected updateForm(bulletin: IBulletin): void {
    this.bulletin = bulletin;
    this.bulletinFormService.resetForm(this.editForm, bulletin);

    this.elevesSharedCollection.update(eleves => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, bulletin.eleve));
  }

  protected loadRelationshipsOptions(): void {
    this.eleveService
      .query()
      .pipe(map((res: HttpResponse<IEleve[]>) => res.body ?? []))
      .pipe(map((eleves: IEleve[]) => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, this.bulletin?.eleve)))
      .subscribe((eleves: IEleve[]) => this.elevesSharedCollection.set(eleves));
  }
}
