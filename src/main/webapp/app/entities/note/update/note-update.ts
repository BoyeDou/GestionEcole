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
import { IMatiere } from 'app/entities/matiere/matiere.model';
import { MatiereService } from 'app/entities/matiere/service/matiere.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { INote } from '../note.model';
import { NoteService } from '../service/note.service';

import { NoteFormGroup, NoteFormService } from './note-form.service';

@Component({
  selector: 'jhi-note-update',
  templateUrl: './note-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class NoteUpdate implements OnInit {
  readonly isSaving = signal(false);
  note: INote | null = null;

  elevesSharedCollection = signal<IEleve[]>([]);
  matieresSharedCollection = signal<IMatiere[]>([]);

  protected noteService = inject(NoteService);
  protected noteFormService = inject(NoteFormService);
  protected eleveService = inject(EleveService);
  protected matiereService = inject(MatiereService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: NoteFormGroup = this.noteFormService.createNoteFormGroup();

  compareEleve = (o1: IEleve | null, o2: IEleve | null): boolean => this.eleveService.compareEleve(o1, o2);
  compareMatiere = (o1: IMatiere | null, o2: IMatiere | null): boolean => this.matiereService.compareMatiere(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ note }) => {
      this.note = note;
      if (note) {
        this.updateForm(note);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const note = this.noteFormService.getNote(this.editForm);
    if (note.id === null) {
      this.subscribeToSaveResponse(this.noteService.create(note));
    } else {
      this.subscribeToSaveResponse(this.noteService.update(note));
    }
  }

  protected subscribeToSaveResponse(result: Observable<INote | null>): void {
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

  protected updateForm(note: INote): void {
    this.note = note;
    this.noteFormService.resetForm(this.editForm, note);

    this.elevesSharedCollection.update(eleves => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, note.eleve));
    this.matieresSharedCollection.update(matieres => this.matiereService.addMatiereToCollectionIfMissing<IMatiere>(matieres, note.matiere));
  }

  protected loadRelationshipsOptions(): void {
    this.eleveService
      .query()
      .pipe(map((res: HttpResponse<IEleve[]>) => res.body ?? []))
      .pipe(map((eleves: IEleve[]) => this.eleveService.addEleveToCollectionIfMissing<IEleve>(eleves, this.note?.eleve)))
      .subscribe((eleves: IEleve[]) => this.elevesSharedCollection.set(eleves));

    this.matiereService
      .query()
      .pipe(map((res: HttpResponse<IMatiere[]>) => res.body ?? []))
      .pipe(map((matieres: IMatiere[]) => this.matiereService.addMatiereToCollectionIfMissing<IMatiere>(matieres, this.note?.matiere)))
      .subscribe((matieres: IMatiere[]) => this.matieresSharedCollection.set(matieres));
  }
}
