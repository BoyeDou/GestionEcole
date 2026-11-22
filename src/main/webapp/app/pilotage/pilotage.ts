import { Component, OnInit, inject, signal } from '@angular/core';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { FormatMediumDatePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';

import { PilotageData } from './pilotage.model';
import { PilotageService } from './pilotage.service';

@Component({
  selector: 'jhi-pilotage',
  templateUrl: './pilotage.html',
  styleUrl: './pilotage.scss',
  imports: [FontAwesomeModule, TranslateModule, TranslateDirective, FormatMediumDatePipe],
})
export default class Pilotage implements OnInit {
  readonly data = signal<PilotageData | null>(null);
  readonly isLoading = signal(false);
  readonly error = signal(false);
  readonly relanceMessage = signal<string | null>(null);

  private readonly pilotageService = inject(PilotageService);
  private readonly translateService = inject(TranslateService);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading.set(true);
    this.error.set(false);
    this.pilotageService.get().subscribe({
      next: data => {
        this.data.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.isLoading.set(false);
      },
    });
  }

  relancerImpayes(): void {
    if (!window.confirm(this.translateService.instant('pilotage.relance.confirm'))) {
      return;
    }
    this.relanceMessage.set(null);
    this.pilotageService.relancerImpayes().subscribe({
      next: result => {
        this.relanceMessage.set(
          this.translateService.instant('pilotage.relance.success', {
            eleves: result.elevesNotifies,
            factures: result.facturesImpayees,
          }),
        );
        this.load();
      },
      error: () => this.relanceMessage.set(this.translateService.instant('pilotage.relance.error')),
    });
  }

  formatMontant(value?: number | null): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return `${new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 0 }).format(value)} F`;
  }

  formatTaux(value?: number | null): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return `${new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 1 }).format(value)} %`;
  }

  formatMoyenne(value?: number | null): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return new Intl.NumberFormat('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 2 }).format(value);
  }

  maxRecette(): number {
    return Math.max(1, ...(this.data()?.recettesParMois?.map(item => item.montant) ?? [1]));
  }

  maxAbsences(): number {
    return Math.max(1, ...(this.data()?.absencesParClasse?.map(item => item.nombre) ?? [1]));
  }

  barHeight(value: number, max: number): string {
    return `${Math.max(4, Math.round((value / max) * 100))}%`;
  }
}
