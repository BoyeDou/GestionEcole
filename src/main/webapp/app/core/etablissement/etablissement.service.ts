import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';

import { AccountService } from 'app/core/auth/account.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { Etablissement, ETABLISSEMENT_STORAGE_KEY } from './etablissement.constants';

@Injectable({ providedIn: 'root' })
export class EtablissementService {
  readonly current = signal<Etablissement | null>(null);
  readonly etablissements = signal<Etablissement[]>([]);

  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly accountService = inject(AccountService);
  private chargePour: string | null = null;

  /**
   * Charge l'etablissement de l'utilisateur connecte et, pour un super-admin,
   * la liste des etablissements. Le chargement est refait si l'utilisateur change.
   */
  charger(login: string | null = this.accountService.account()?.login ?? null): void {
    if (!login || this.chargePour === login) {
      return;
    }
    this.chargePour = login;
    this.current.set(null);
    this.etablissements.set([]);
    this.http.get<Etablissement>(this.applicationConfigService.getEndpointFor('api/etablissements/current')).subscribe({
      next: etablissement => this.current.set(etablissement),
      error: () => this.current.set(null),
    });
    if (this.accountService.hasAnyAuthority('ROLE_SUPER_ADMIN')) {
      this.http.get<Etablissement[]>(this.applicationConfigService.getEndpointFor('api/etablissements')).subscribe({
        next: liste => this.etablissements.set(liste),
        error: () => this.etablissements.set([]),
      });
    }
  }

  selectionner(id: number): void {
    localStorage.setItem(ETABLISSEMENT_STORAGE_KEY, String(id));
    window.location.reload();
  }

  /** Force le rechargement de l'ecole courante et de la liste (apres une creation). */
  rafraichir(): void {
    this.chargePour = null;
    this.charger();
  }

  effacerSelection(): void {
    localStorage.removeItem(ETABLISSEMENT_STORAGE_KEY);
  }
}
