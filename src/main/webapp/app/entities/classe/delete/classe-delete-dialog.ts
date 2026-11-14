import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';

import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { TranslateDirective } from 'app/shared/language';
import { IClasse } from '../classe.model';
import { ClasseService } from '../service/classe.service';

@Component({
  templateUrl: './classe-delete-dialog.html',
  imports: [TranslateDirective, TranslateModule, FormsModule, FontAwesomeModule],
})
export class ClasseDeleteDialog {
  classe?: IClasse;

  protected readonly classeService = inject(ClasseService);
  protected readonly activeModal = inject(NgbActiveModal);
  protected readonly errorMessage = signal<string | null>(null);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.errorMessage.set(null);
    this.classeService.delete(id).subscribe({
      next: () => {
        this.activeModal.close(ITEM_DELETED_EVENT);
      },
      error: (error: HttpErrorResponse) => {
        const key = error.error?.message;
        if (typeof key === 'string' && key.startsWith('error.')) {
          this.errorMessage.set(key);
        } else {
          this.errorMessage.set(this.fallbackMessage(error.status));
        }
      },
    });
  }

  private fallbackMessage(status: number): string {
    switch (status) {
      case 0:
        return 'global.server.not.reachable';
      case 403:
        return 'error.http.403';
      case 404:
        return 'error.http.404';
      case 500:
        return 'error.http.500';
      default:
        return 'error.http.400';
    }
  }
}
