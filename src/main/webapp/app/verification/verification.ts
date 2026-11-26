import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';

import { TranslateDirective } from 'app/shared/language';

import { VerificationService } from './verification.service';
import { IVerification } from './verification.model';

type EtatVerification = 'chargement' | 'valide' | 'invalide' | 'erreur';

@Component({
  selector: 'jhi-verification',
  templateUrl: './verification.html',
  styleUrl: './verification.scss',
  imports: [DecimalPipe, RouterLink, TranslateModule, TranslateDirective],
})
export default class Verification implements OnInit {
  readonly etat = signal<EtatVerification>('chargement');
  readonly verification = signal<IVerification | null>(null);

  private readonly route = inject(ActivatedRoute);
  private readonly verificationService = inject(VerificationService);

  ngOnInit(): void {
    const token = this.route.snapshot.paramMap.get('token');
    if (!token) {
      this.etat.set('invalide');
      return;
    }
    this.verificationService.verifier(token).subscribe({
      next: verification => {
        this.verification.set(verification);
        this.etat.set('valide');
      },
      error: error => this.etat.set(error?.status === 404 ? 'invalide' : 'erreur'),
    });
  }

  estRecu(): boolean {
    return this.verification()?.type === 'RECU';
  }

  estBulletin(): boolean {
    return this.verification()?.type === 'BULLETIN';
  }

  formatDate(value?: string | null): string {
    if (!value) {
      return '';
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleDateString('fr-FR');
  }

  formatDateHeure(value?: string | null): string {
    if (!value) {
      return '';
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
  }
}
