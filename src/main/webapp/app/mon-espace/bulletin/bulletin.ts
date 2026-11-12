import { Component, input } from '@angular/core';

import { TranslateModule } from '@ngx-translate/core';

import { TranslateDirective } from 'app/shared/language';

import { BulletinInfo } from '../mon-espace.model';

@Component({
  selector: 'jhi-bulletin',
  templateUrl: './bulletin.html',
  styleUrl: './bulletin.scss',
  imports: [TranslateDirective, TranslateModule],
})
export default class Bulletin {
  readonly bulletin = input<BulletinInfo | null>(null);

  formatAverage(value?: number | null): string {
    return typeof value === 'number' ? value.toFixed(2) : '—';
  }

  formatRank(value?: number | null): string {
    if (typeof value !== 'number') {
      return '—';
    }
    return value === 1 ? '1er' : `${value}e`;
  }

  formatDate(value?: string | null): string {
    if (!value) {
      return '—';
    }
    const [year, month, day] = value.split('-');
    return day && month && year ? `${day}/${month}/${year}` : value;
  }

  appreciationFor(moyenne?: number | null): string | null {
    if (typeof moyenne !== 'number') {
      return null;
    }
    if (moyenne >= 16) {
      return 'EXCELLENT';
    }
    if (moyenne >= 14) {
      return 'TRES_BIEN';
    }
    if (moyenne >= 12) {
      return 'BIEN';
    }
    if (moyenne >= 10) {
      return 'ASSEZ_BIEN';
    }
    return 'INSUFFISANT';
  }

  appreciationKey(appreciation?: string | null): string {
    const keys: Record<string, string> = {
      EXCELLENT: 'monEspace.bulletin.appreciation.excellent',
      TRES_BIEN: 'monEspace.bulletin.appreciation.tresBien',
      BIEN: 'monEspace.bulletin.appreciation.bien',
      ASSEZ_BIEN: 'monEspace.bulletin.appreciation.assezBien',
      INSUFFISANT: 'monEspace.bulletin.appreciation.insuffisant',
    };
    return appreciation ? (keys[appreciation] ?? '') : '';
  }
}
