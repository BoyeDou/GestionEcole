import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { finalize } from 'rxjs';

import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { TranslateDirective } from 'app/shared/language';
import { IParent } from '../parent.model';
import { ParentService } from '../service/parent.service';

@Component({
  templateUrl: './parent-delete-dialog.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, FormsModule],
})
export class ParentDeleteDialog {
  parent?: IParent;
  readonly isDeleting = signal(false);

  protected readonly parentService = inject(ParentService);
  protected readonly activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.isDeleting.set(true);
    this.parentService
      .delete(id)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => this.activeModal.close(ITEM_DELETED_EVENT),
      });
  }
}
