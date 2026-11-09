import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IEnseignant } from '../enseignant.model';

@Component({
  selector: 'jhi-enseignant-detail',
  templateUrl: './enseignant-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatePipe],
})
export class EnseignantDetail {
  readonly enseignant = input<IEnseignant | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
