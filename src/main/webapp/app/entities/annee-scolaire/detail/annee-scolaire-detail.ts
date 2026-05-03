import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IAnneeScolaire } from '../annee-scolaire.model';

@Component({
  selector: 'jhi-annee-scolaire-detail',
  templateUrl: './annee-scolaire-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatePipe],
})
export class AnneeScolaireDetail {
  readonly anneeScolaire = input<IAnneeScolaire | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
