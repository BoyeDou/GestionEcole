import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IInscription } from 'app/entities/inscription/inscription.model';
import { InscriptionService } from 'app/entities/inscription/service/inscription.service';
import { IMatiere } from 'app/entities/matiere/matiere.model';
import { MatiereService } from 'app/entities/matiere/service/matiere.service';
import { INote } from 'app/entities/note/note.model';
import { NoteService } from 'app/entities/note/service/note.service';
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
  notesSharedCollection = signal<INote[]>([]);
  inscriptionsSharedCollection = signal<IInscription[]>([]);

  protected classeService = inject(ClasseService);
  protected classeFormService = inject(ClasseFormService);
  protected matiereService = inject(MatiereService);
  protected noteService = inject(NoteService);
  protected inscriptionService = inject(InscriptionService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ClasseFormGroup = this.classeFormService.createClasseFormGroup();

  compareMatiere = (o1: IMatiere | null, o2: IMatiere | null): boolean => this.matiereService.compareMatiere(o1, o2);

  compareNote = (o1: INote | null, o2: INote | null): boolean => this.noteService.compareNote(o1, o2);

  compareInscription = (o1: IInscription | null, o2: IInscription | null): boolean => this.inscriptionService.compareInscription(o1, o2);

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
      this.subscribeToSaveResponse(this.classeService.update(classe));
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

    this.matieresSharedCollection.update(matieres =>
      this.matiereService.addMatiereToCollectionIfMissing<IMatiere>(matieres, classe.matiere),
    );
    this.notesSharedCollection.update(notes => this.noteService.addNoteToCollectionIfMissing<INote>(notes, classe.note));
    this.inscriptionsSharedCollection.update(inscriptions =>
      this.inscriptionService.addInscriptionToCollectionIfMissing<IInscription>(inscriptions, classe.inscription),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.matiereService
      .query()
      .pipe(map((res: HttpResponse<IMatiere[]>) => res.body ?? []))
      .pipe(map((matieres: IMatiere[]) => this.matiereService.addMatiereToCollectionIfMissing<IMatiere>(matieres, this.classe?.matiere)))
      .subscribe((matieres: IMatiere[]) => this.matieresSharedCollection.set(matieres));

    this.noteService
      .query()
      .pipe(map((res: HttpResponse<INote[]>) => res.body ?? []))
      .pipe(map((notes: INote[]) => this.noteService.addNoteToCollectionIfMissing<INote>(notes, this.classe?.note)))
      .subscribe((notes: INote[]) => this.notesSharedCollection.set(notes));

    this.inscriptionService
      .query()
      .pipe(map((res: HttpResponse<IInscription[]>) => res.body ?? []))
      .pipe(
        map((inscriptions: IInscription[]) =>
          this.inscriptionService.addInscriptionToCollectionIfMissing<IInscription>(inscriptions, this.classe?.inscription),
        ),
      )
      .subscribe((inscriptions: IInscription[]) => this.inscriptionsSharedCollection.set(inscriptions));
  }
}
