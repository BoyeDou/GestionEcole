import { Component, OnInit, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { IClasse } from 'app/entities/classe/classe.model';
import { ClasseService } from 'app/entities/classe/service/classe.service';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { downloadBlob } from 'app/shared/util/download';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { EleveDeleteDialog } from '../delete/eleve-delete-dialog';
import { IEleve } from '../eleve.model';
import { EleveService } from '../service/eleve.service';

@Component({
  selector: 'jhi-eleve',
  templateUrl: './eleve.html',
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
export class Eleve implements OnInit {
  subscription: Subscription | null = null;
  readonly eleves = signal<IEleve[]>([]);
  readonly classes = signal<IClasse[]>([]);
  readonly selectedClasseId = signal<number | null>(null);
  readonly page = signal(0);
  readonly pageSize = 20;
  readonly hasNext = computed(() => this.eleves().length >= this.pageSize);
  inclureArchives = false;

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly eleveService = inject(EleveService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.eleveService.elevesResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);
  private readonly classeService = inject(ClasseService);

  constructor() {
    effect(() => {
      this.eleves.set(this.fillComponentAttributesFromResponseBody([...this.eleveService.eleves()]));
    });
  }

  trackId = (item: IEleve): number => this.eleveService.getEleveIdentifier(item);

  sexeLabel(sexe?: string | null): string {
    if (sexe === 'M' || sexe === 'MASCULIN') {
      return 'Masculin';
    }
    if (sexe === 'F' || sexe === 'FEMININ') {
      return 'Féminin';
    }
    return sexe && sexe.trim() !== '' ? sexe : '—';
  }

  ngOnInit(): void {
    this.loadClasses();
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.eleves().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  protected loadClasses(): void {
    this.classeService.query().subscribe({
      next: response => this.classes.set(response.body ?? []),
      error: () => this.classes.set([]),
    });
  }

  onClasseChange(value: string | number | null): void {
    this.selectedClasseId.set(value === null || value === '' ? null : Number(value));
    this.page.set(0);
    this.load();
  }

  delete(eleve: IEleve): void {
    const modalRef = this.modalService.open(EleveDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.eleve = eleve;
    // unsubscribe not needed because closed completes on modal close
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  restaurer(eleve: IEleve): void {
    this.eleveService.restaurer(eleve.id).subscribe(() => this.load());
  }

  load(): void {
    this.queryBackend();
  }

  resetPage(): void {
    this.page.set(0);
    this.load();
  }

  exportCsv(): void {
    this.eleveService.exportCsv(this.inclureArchives).subscribe(blob => downloadBlob(blob, 'eleves.csv'));
  }

  previousPage(): void {
    if (this.page() > 0) {
      this.page.update(value => value - 1);
      this.load();
    }
  }

  nextPage(): void {
    if (this.hasNext()) {
      this.page.update(value => value + 1);
      this.load();
    }
  }

  navigateToWithComponentValues(event: SortState): void {
    this.page.set(0);
    this.handleNavigation(event);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
  }

  protected refineData(data: IEleve[]): IEleve[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: IEleve[]): IEleve[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
      inclureArchives: this.inclureArchives,
      page: this.page(),
      size: this.pageSize,
    };
    if (this.selectedClasseId() !== null) {
      queryObject.classeId = this.selectedClasseId();
    }
    this.eleveService.elevesParams.set(queryObject);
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
}
