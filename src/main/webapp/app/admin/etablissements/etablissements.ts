import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { TranslateModule } from '@ngx-translate/core';

import { EtablissementService } from 'app/core/etablissement/etablissement.service';
import { Etablissement, EtablissementPayload } from 'app/core/etablissement/etablissement.constants';
import { TranslateDirective } from 'app/shared/language';

import { GestionEtablissementsService } from './etablissements.service';

/**
 * Ecran d'administration des ecoles, reserve au super-administrateur.
 *
 * <p>La desactivation remplace la suppression : une ecole inactive n'apparait
 * plus dans le selecteur et ses utilisateurs ne peuvent plus se connecter, mais
 * ses donnees sont conservees.</p>
 */
@Component({
  selector: 'jhi-etablissements',
  imports: [ReactiveFormsModule, TranslateModule, TranslateDirective],
  templateUrl: './etablissements.html',
})
export default class Etablissements implements OnInit {
  readonly etablissements = signal<Etablissement[]>([]);
  readonly chargement = signal(false);
  readonly enregistrement = signal(false);
  readonly formulaireOuvert = signal(false);
  readonly edition = signal<Etablissement | null>(null);
  readonly succes = signal<string | null>(null);
  readonly erreur = signal<string | null>(null);

  readonly formulaire = inject(FormBuilder).nonNullable.group({
    code: ['', [Validators.required, Validators.maxLength(50)]],
    nom: ['', [Validators.required, Validators.maxLength(150)]],
    adresse: ['', [Validators.maxLength(255)]],
    telephone: ['', [Validators.maxLength(30)]],
    email: ['', [Validators.email, Validators.maxLength(254)]],
    logoUrl: ['', [Validators.maxLength(256)]],
    actif: [true],
  });

  private readonly gestionEtablissementsService = inject(GestionEtablissementsService);
  private readonly etablissementService = inject(EtablissementService);

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.gestionEtablissementsService.lister().subscribe({
      next: liste => {
        this.etablissements.set(liste);
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set('Impossible de charger les établissements.');
        this.chargement.set(false);
      },
    });
  }

  nouvelle(): void {
    this.edition.set(null);
    this.erreur.set(null);
    this.succes.set(null);
    this.formulaire.reset({
      code: '',
      nom: '',
      adresse: '',
      telephone: '',
      email: '',
      logoUrl: '',
      actif: true,
    });
    this.formulaireOuvert.set(true);
  }

  modifier(etablissement: Etablissement): void {
    this.edition.set(etablissement);
    this.erreur.set(null);
    this.succes.set(null);
    this.formulaire.reset({
      code: etablissement.code,
      nom: etablissement.nom,
      adresse: etablissement.adresse ?? '',
      telephone: etablissement.telephone ?? '',
      email: etablissement.email ?? '',
      logoUrl: etablissement.logoUrl ?? '',
      actif: etablissement.actif,
    });
    this.formulaireOuvert.set(true);
  }

  annuler(): void {
    this.formulaireOuvert.set(false);
    this.edition.set(null);
  }

  enregistrer(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    const valeurs = this.formulaire.getRawValue();
    const payload: EtablissementPayload = {
      code: valeurs.code.trim(),
      nom: valeurs.nom.trim(),
      adresse: valeurs.adresse.trim() || null,
      telephone: valeurs.telephone.trim() || null,
      email: valeurs.email.trim() || null,
      logoUrl: valeurs.logoUrl.trim() || null,
      actif: valeurs.actif,
    };
    const edition = this.edition();
    this.enregistrement.set(true);
    this.erreur.set(null);
    const requete = edition
      ? this.gestionEtablissementsService.modifier(edition.id, payload)
      : this.gestionEtablissementsService.creer(payload);
    requete.subscribe({
      next: () => {
        this.enregistrement.set(false);
        this.succes.set(edition ? 'Établissement mis à jour.' : 'Établissement créé.');
        this.formulaireOuvert.set(false);
        this.edition.set(null);
        this.charger();
        this.etablissementService.rafraichir();
      },
      error: (reponse: { error?: { detail?: string; title?: string } }) => {
        this.enregistrement.set(false);
        this.erreur.set(reponse.error?.detail ?? reponse.error?.title ?? "L'enregistrement a échoué.");
      },
    });
  }

  basculerActif(etablissement: Etablissement): void {
    const payload: EtablissementPayload = {
      code: etablissement.code,
      nom: etablissement.nom,
      adresse: etablissement.adresse ?? null,
      telephone: etablissement.telephone ?? null,
      email: etablissement.email ?? null,
      logoUrl: etablissement.logoUrl ?? null,
      actif: !etablissement.actif,
    };
    this.erreur.set(null);
    this.succes.set(null);
    this.gestionEtablissementsService.modifier(etablissement.id, payload).subscribe({
      next: misAJour => {
        this.succes.set(misAJour.actif ? 'Établissement réactivé.' : 'Établissement désactivé.');
        this.charger();
        this.etablissementService.rafraichir();
      },
      error: (reponse: { error?: { detail?: string; title?: string } }) => {
        this.erreur.set(reponse.error?.detail ?? reponse.error?.title ?? 'La mise à jour a échoué.');
      },
    });
  }

  estEcoleParDefaut(etablissement: Etablissement): boolean {
    return etablissement.id === 1;
  }
}
