import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { filter, tap } from 'rxjs';

import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { ParentDeleteDialog } from '../delete/parent-delete-dialog';
import { IParent } from '../parent.model';
import { ParentService } from '../service/parent.service';

@Component({
  selector: 'jhi-parent',
  templateUrl: './parent.html',
  imports: [RouterLink, FontAwesomeModule, AlertError, Alert, TranslateDirective, TranslateModule],
})
export class Parent implements OnInit {
  readonly parents = signal<IParent[]>([]);
  readonly isLoading = signal(false);

  protected readonly parentService = inject(ParentService);
  protected readonly modalService = inject(NgbModal);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading.set(true);
    this.parentService.query().subscribe({
      next: parents => {
        this.parents.set(parents);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false),
    });
  }

  delete(parent: IParent): void {
    const modalRef = this.modalService.open(ParentDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.parent = parent;
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  trackId = (item: IParent): number => item.id;
}
