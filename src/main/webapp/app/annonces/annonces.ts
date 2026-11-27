import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { IClasse } from 'app/entities/classe/classe.model';
import { TranslateDirective } from 'app/shared/language';

import { IAnnonce, IAnnonceRequest } from './annonce.model';
import { AnnonceService } from './annonce.service';

@Component({
  selector: 'jhi-annonces',
  templateUrl: './annonces.html',
  styleUrl: './annonces.scss',
  imports: [FormsModule, DatePipe, TranslateModule, TranslateDirective],
})
export default class Annonces implements OnInit {
  readonly annonces = signal<IAnnonce[]>([]);
  readonly classes = signal<IClasse[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal(false);
  readonly feedback = signal<string | null>(null);

  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly titre = signal('');
  readonly contenu = signal('');
  readonly roles = signal<string[]>([]);
  readonly classeIds = signal<number[]>([]);
  readonly expiration = signal('');
  readonly epinglee = signal(false);

  readonly account = inject(AccountService).account;
  readonly canManage = computed(() => {
    const authorities = this.account()?.authorities ?? [];
    return authorities.includes('ROLE_ADMIN') || authorities.includes('ROLE_DIRECTION');
  });

  readonly roleOptions = ['ROLE_ADMIN', 'ROLE_DIRECTION', 'ROLE_PROFESSEUR', 'ROLE_ELEVE', 'ROLE_PARENT'];

  private readonly annonceService = inject(AnnonceService);
  private readonly translateService = inject(TranslateService);

  ngOnInit(): void {
    this.load();
    if (this.canManage()) {
      this.annonceService.classes().subscribe({
        next: classes => this.classes.set(classes),
        error: () => this.classes.set([]),
      });
    }
  }

  load(): void {
    this.loading.set(true);
    this.error.set(false);
    const requete = this.canManage() ? this.annonceService.listAdmin() : this.annonceService.list();
    requete.subscribe({
      next: annonces => {
        this.annonces.set(annonces);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.resetForm();
    this.showForm.set(true);
  }

  openEdit(annonce: IAnnonce): void {
    this.editingId.set(annonce.id);
    this.titre.set(annonce.titre);
    this.contenu.set(annonce.contenu);
    this.roles.set([...annonce.roles]);
    this.classeIds.set(annonce.classes.map(classe => classe.id));
    this.expiration.set(annonce.dateExpiration ? annonce.dateExpiration.slice(0, 10) : '');
    this.epinglee.set(annonce.epinglee);
    this.showForm.set(true);
  }

  cancel(): void {
    this.showForm.set(false);
    this.resetForm();
  }

  toggleRole(role: string): void {
    this.roles.update(roles => (roles.includes(role) ? roles.filter(valeur => valeur !== role) : [...roles, role]));
  }

  toggleClasse(id: number): void {
    this.classeIds.update(ids => (ids.includes(id) ? ids.filter(valeur => valeur !== id) : [...ids, id]));
  }

  isRoleSelected(role: string): boolean {
    return this.roles().includes(role);
  }

  isClasseSelected(id: number): boolean {
    return this.classeIds().includes(id);
  }

  save(): void {
    const titre = this.titre().trim();
    const contenu = this.contenu().trim();
    if (!titre || !contenu || this.saving()) {
      return;
    }
    const payload: IAnnonceRequest = {
      titre,
      contenu,
      roles: this.roles(),
      classeIds: this.classeIds(),
      dateExpiration: this.expiration() ? new Date(`${this.expiration()}T23:59:59`).toISOString() : null,
      epinglee: this.epinglee(),
    };
    this.saving.set(true);
    const id = this.editingId();
    const requete = id ? this.annonceService.update(id, payload) : this.annonceService.create(payload);
    requete.subscribe({
      next: () => {
        this.saving.set(false);
        this.showForm.set(false);
        this.resetForm();
        this.feedback.set('annonces.saved');
        this.load();
      },
      error: () => {
        this.saving.set(false);
        this.feedback.set('annonces.errorSave');
      },
    });
  }

  archive(annonce: IAnnonce): void {
    if (!window.confirm(this.translateService.instant('annonces.confirmArchive'))) {
      return;
    }
    this.annonceService.archive(annonce.id).subscribe({
      next: () => {
        this.feedback.set('annonces.archived');
        this.load();
      },
      error: () => this.feedback.set('annonces.errorSave'),
    });
  }

  roleKey(role: string): string {
    const keys: Record<string, string> = {
      ROLE_ADMIN: 'annonces.roles.admin',
      ROLE_DIRECTION: 'annonces.roles.direction',
      ROLE_PROFESSEUR: 'annonces.roles.professeur',
      ROLE_ELEVE: 'annonces.roles.eleve',
      ROLE_PARENT: 'annonces.roles.parent',
    };
    return keys[role] ?? 'annonces.roles.parent';
  }

  private resetForm(): void {
    this.editingId.set(null);
    this.titre.set('');
    this.contenu.set('');
    this.roles.set([]);
    this.classeIds.set([]);
    this.expiration.set('');
    this.epinglee.set(false);
  }
}
