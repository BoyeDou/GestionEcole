import { Component, OnInit, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { IClasse } from 'app/entities/classe/classe.model';
import { ClasseService } from 'app/entities/classe/service/classe.service';
import { NoteDeleteDialog } from '../delete/note-delete-dialog';
import { INote } from '../note.model';
import { NoteService } from '../service/note.service';

interface NoteLigne {
  eleve: { id: number; matricule?: string | null; prenom?: string | null; nom?: string | null };
  matiere: string;
  devoir1: INote | null;
  devoir2: INote | null;
  composition: INote | null;
}

@Component({
  selector: 'jhi-note',
  templateUrl: './note.html',
  styleUrl: './note.scss',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    SortDirective,
    SortByDirective,
    TranslateDirective,
    TranslateModule,
    FormatMediumDatePipe,
  ],
})
export class Note implements OnInit {
  subscription: Subscription | null = null;
  readonly notes = signal<INote[]>([]);
  readonly classes = signal<IClasse[]>([]);
  readonly selectedClasseId = signal<number | null>(null);
  readonly selectedMatiere = signal('');
  readonly selectedSemestre = signal(1);

  sortState = sortStateSignal({});

  readonly selectedClasse = computed<IClasse | null>(() => this.classes().find(classe => classe.id === this.selectedClasseId()) ?? null);

  readonly matieresClasse = computed<string[]>(() =>
    [...new Set((this.selectedClasse()?.matieres ?? []).map(matiere => matiere.nommatiere).filter((nom): nom is string => !!nom))].sort(
      (a, b) => a.localeCompare(b, 'fr', { sensitivity: 'base' }),
    ),
  );

  /** Notes des eleves de la classe selectionnee, filtrees par matiere si besoin. */
  readonly notesClasse = computed<INote[]>(() => {
    const classe = this.selectedClasse();
    if (!classe) {
      return this.notes();
    }
    const eleveIds = new Set((classe.eleves ?? []).map(eleve => eleve.id));
    const matiere = this.selectedMatiere();
    return this.notes().filter(note => {
      const eleveId = note.eleve?.id;
      return (
        eleveId !== undefined &&
        eleveIds.has(eleveId) &&
        (matiere === '' || note.matiere?.nommatiere === matiere) &&
        (note.semestre ?? 1) === this.selectedSemestre()
      );
    });
  });

  readonly lignesNotes = computed<NoteLigne[]>(() => {
    const classe = this.selectedClasse();
    if (!classe) {
      return [];
    }
    const matieres = this.selectedMatiere() ? [this.selectedMatiere()] : this.matieresClasse();
    const lignes: NoteLigne[] = [];
    for (const eleve of classe.eleves ?? []) {
      const eleveId = eleve.id;
      if (eleveId === undefined) {
        continue;
      }
      for (const nomMatiere of matieres) {
        const notesMatiere = this.notes().filter(
          note => note.eleve?.id === eleveId && note.matiere?.nommatiere === nomMatiere && (note.semestre ?? 1) === this.selectedSemestre(),
        );
        const devoirs = notesMatiere.filter(note => note.typenote === 'Devoir').sort((a, b) => a.id - b.id);
        const compositions = notesMatiere.filter(note => note.typenote === 'Composition').sort((a, b) => a.id - b.id);
        if (devoirs.length === 0 && compositions.length === 0) {
          continue;
        }
        lignes.push({
          eleve: { ...eleve, id: eleveId },
          matiere: nomMatiere,
          devoir1: devoirs[0] ?? null,
          devoir2: devoirs[1] ?? null,
          composition: compositions[0] ?? null,
        });
      }
    }
    return lignes.sort(
      (a, b) =>
        (a.eleve.matricule ?? '').localeCompare(b.eleve.matricule ?? '') ||
        a.matiere.localeCompare(b.matiere, 'fr', { sensitivity: 'base' }),
    );
  });

  readonly elevesNotes = computed(() => new Set(this.notesClasse().map(note => note.eleve?.id)).size);

  readonly router = inject(Router);
  protected readonly noteService = inject(NoteService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.noteService.notesResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected readonly classeService = inject(ClasseService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.notes.set(this.fillComponentAttributesFromResponseBody([...this.noteService.notes()]));
    });
  }

  trackId = (item: INote): number => this.noteService.getNoteIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.notes().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
    this.loadClasses();
  }

  selectClasse(value: string): void {
    this.selectedClasseId.set(value === '' ? null : Number(value));
    this.selectedMatiere.set('');
  }

  selectMatiere(value: string): void {
    this.selectedMatiere.set(value);
  }

  selectSemestre(value: string): void {
    this.selectedSemestre.set(Number(value) === 2 ? 2 : 1);
  }

  delete(note: INote): void {
    const modalRef = this.modalService.open(NoteDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.note = note;
    // unsubscribe not needed because closed completes on modal close
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  load(): void {
    this.queryBackend();
  }

  navigateToWithComponentValues(event: SortState): void {
    this.handleNavigation(event);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
  }

  protected refineData(data: INote[]): INote[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: INote[]): INote[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.noteService.notesParams.set(queryObject);
  }

  protected handleNavigation(sortState: SortState): void {
    const queryParamsObj = {
      sort: this.sortService.buildSortParam(sortState),
    };

    this.router.navigate(['./'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }

  private loadClasses(): void {
    this.classeService.query().subscribe({
      next: response => {
        const classes = (response.body ?? []).filter(classe => (classe.eleves ?? []).length > 0);
        this.classes.set(classes);
        if (!classes.some(classe => classe.id === this.selectedClasseId())) {
          const premiere = classes.find(classe => (classe.eleves ?? []).length > 0) ?? classes[0];
          this.selectedClasseId.set(classes.length === 0 ? null : premiere.id);
        }
      },
    });
  }
}
