import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IMatiere } from 'app/entities/matiere/matiere.model';
import { MatiereService } from 'app/entities/matiere/service/matiere.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IClasse } from '../classe.model';
import { ClasseService } from '../service/classe.service';

import { ClasseFormGroup, ClasseFormService } from './classe-form.service';

@Component({
  selector: 'jhi-classe-update',
  templateUrl: './classe-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ClasseUpdate implements OnInit {
  readonly isSaving = signal(false);
  classe: IClasse | null = null;

  matieresSharedCollection = signal<IMatiere[]>([]);

  protected classeService = inject(ClasseService);
  protected classeFormService = inject(ClasseFormService);
  protected matiereService = inject(MatiereService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ClasseFormGroup = this.classeFormService.createClasseFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ classe }) => {
      this.classe = classe;
      if (classe) {
        this.updateForm(classe);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const classe = this.classeFormService.getClasse(this.editForm);
    if (classe.id === null) {
      this.subscribeToSaveResponse(this.classeService.create(classe));
    } else {
      this.subscribeToSaveResponse(this.classeService.update({ ...classe, id: classe.id }));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IClasse | null>): void {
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

  protected updateForm(classe: IClasse): void {
    this.classe = classe;
    this.classeFormService.resetForm(this.editForm, classe);
  }

  protected loadRelationshipsOptions(): void {
    this.matiereService
      .query()
      .pipe(map((res: HttpResponse<IMatiere[]>) => res.body ?? []))
      .subscribe((matieres: IMatiere[]) => this.matieresSharedCollection.set(matieres));
  }
}
