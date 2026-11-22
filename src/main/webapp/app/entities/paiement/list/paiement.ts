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
import { downloadBlob } from 'app/shared/util/download';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { PaiementDeleteDialog } from '../delete/paiement-delete-dialog';
import { IPaiement } from '../paiement.model';
import { PaiementService } from '../service/paiement.service';

@Component({
  selector: 'jhi-paiement',
  templateUrl: './paiement.html',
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
export class Paiement implements OnInit {
  subscription: Subscription | null = null;
  readonly paiements = signal<IPaiement[]>([]);
  readonly page = signal(0);
  readonly pageSize = 20;
  readonly hasNext = computed(() => this.paiements().length >= this.pageSize);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly paiementService = inject(PaiementService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.paiementService.paiementsResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.paiements.set(this.fillComponentAttributesFromResponseBody([...this.paiementService.paiements()]));
    });
  }

  trackId = (item: IPaiement): number => this.paiementService.getPaiementIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.paiements().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  annuler(paiement: IPaiement): void {
    const modalRef = this.modalService.open(PaiementDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.paiement = paiement;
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

  exportCsv(): void {
    this.paiementService.exportCsv().subscribe(blob => downloadBlob(blob, 'paiements.csv'));
  }

  telechargerRecu(paiement: IPaiement): void {
    this.paiementService.recuPdf(paiement.id).subscribe(blob => downloadBlob(blob, `recu-paiement-${paiement.id}.pdf`));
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

  protected refineData(data: IPaiement[]): IPaiement[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: IPaiement[]): IPaiement[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
      page: this.page(),
      size: this.pageSize,
    };
    this.paiementService.paiementsParams.set(queryObject);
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
