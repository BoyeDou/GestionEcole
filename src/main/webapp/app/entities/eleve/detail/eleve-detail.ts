import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { IEleve } from '../eleve.model';

@Component({
  selector: 'jhi-eleve-detail',
  templateUrl: './eleve-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink, FormatMediumDatePipe],
})
export class EleveDetail {
  readonly eleve = input<IEleve | null>(null);

  sexeLabel(sexe?: string | null): string {
    if (sexe === 'M' || sexe === 'MASCULIN') {
      return 'Masculin';
    }
    if (sexe === 'F' || sexe === 'FEMININ') {
      return 'Féminin';
    }
    return sexe && sexe.trim() !== '' ? sexe : '—';
  }

  previousState(): void {
    globalThis.history.back();
  }
}
