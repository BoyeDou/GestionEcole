import { HttpResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IEnseignant } from 'app/entities/enseignant/enseignant.model';
import { EnseignantService } from 'app/entities/enseignant/service/enseignant.service';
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
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, DatePipe],
})
export class ClasseUpdate implements OnInit {
  readonly isSaving = signal(false);
  classe: IClasse | null = null;

  matieresSharedCollection = signal<IMatiere[]>([]);
  enseignantsSharedCollection = signal<IEnseignant[]>([]);

  protected classeService = inject(ClasseService);
  protected classeFormService = inject(ClasseFormService);
  protected matiereService = inject(MatiereService);
  protected enseignantService = inject(EnseignantService);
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

  matiereById(matiereId: number): IMatiere | undefined {
    return this.matieresSharedCollection().find(matiere => matiere.id === matiereId);
  }

  /** Enseignants dont la specialite correspond au nom de la matiere, en conservant
   * l'enseignant deja affecte s'il ne correspond plus (pour ne pas le perdre). */
  enseignantsPourMatiere(matiereId: number, matiere: IMatiere | undefined): IEnseignant[] {
    const eligibles = this.enseignantsEligibles(matiere);
    const actuel = this.enseignantActuel(matiereId);
    if (actuel && !eligibles.some(enseignant => enseignant.id === actuel.id)) {
      return [...eligibles, actuel];
    }
    return eligibles;
  }

  aucunEnseignantSpecialise(matiere: IMatiere | undefined): boolean {
    return this.enseignantsEligibles(matiere).length === 0;
  }

  estHorsSpecialite(enseignant: IEnseignant, matiere: IMatiere): boolean {
    return this.normaliser(enseignant.specialite) !== this.normaliser(matiere.nommatiere);
  }

  enseignantSelection(matiereId: number): number | null {
    return this.editForm.controls.enseignants.value[matiereId] ?? null;
  }

  setEnseignant(matiereId: number, event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.editForm.controls.enseignants.setValue({
      ...this.editForm.controls.enseignants.value,
      [matiereId]: value ? Number(value) : null,
    });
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

    this.enseignantService
      .query()
      .pipe(map((res: HttpResponse<IEnseignant[]>) => res.body ?? []))
      .subscribe((enseignants: IEnseignant[]) => this.enseignantsSharedCollection.set(enseignants));
  }

  private enseignantsEligibles(matiere: IMatiere | undefined): IEnseignant[] {
    if (!matiere?.nommatiere) {
      return [];
    }
    const specialiteMatiere = this.normaliser(matiere.nommatiere);
    return this.enseignantsSharedCollection()
      .filter(enseignant => this.normaliser(enseignant.specialite) === specialiteMatiere)
      .sort((a, b) => `${a.nom ?? ''} ${a.prenom ?? ''}`.localeCompare(`${b.nom ?? ''} ${b.prenom ?? ''}`));
  }

  private enseignantActuel(matiereId: number): IEnseignant | undefined {
    const enseignantId = this.enseignantSelection(matiereId);
    return enseignantId === null ? undefined : this.enseignantsSharedCollection().find(enseignant => enseignant.id === enseignantId);
  }

  private normaliser(value: string | null | undefined): string {
    return (value ?? '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .trim()
      .toLowerCase();
  }
}
