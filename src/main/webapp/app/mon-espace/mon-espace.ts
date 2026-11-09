import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Authority } from 'app/shared/jhipster/constants';
import { TranslateDirective } from 'app/shared/language';

import Bulletin from './bulletin/bulletin';
import { BulletinInfo, ClasseDetail, EleveInfo, MonEspace as MonEspaceData, PaiementEleve } from './mon-espace.model';
import { MonEspaceService } from './mon-espace.service';

interface NoteFeedback {
  eleveId: number;
  type: 'success' | 'error';
}

@Component({
  selector: 'jhi-mon-espace',
  templateUrl: './mon-espace.html',
  styleUrl: './mon-espace.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule, ReactiveFormsModule, Bulletin],
})
export default class MonEspace implements OnInit {
  readonly data = signal<MonEspaceData | null>(null);
  readonly loading = signal(true);
  readonly loadError = signal(false);

  readonly isAdmin = computed(() => this.hasRole(Authority.ADMIN));
  readonly isProfesseur = computed(() => this.hasRole(Authority.PROFESSEUR));
  readonly isEleve = computed(() => this.hasRole(Authority.ELEVE));
  readonly isParent = computed(() => this.hasRole(Authority.PARENT));

  readonly roleLabels = computed(() => (this.data()?.roles ?? []).filter(role => role !== 'ROLE_USER').map(role => this.roleKey(role)));

  /** Classe sélectionnée : pilote l'emploi du temps et, pour un professeur, la liste de ses élèves. */
  readonly selectedClasseId = signal<number | null>(null);
  readonly selectedClasse = computed<ClasseDetail | null>(() => {
    const classes = this.data()?.classesDetail ?? [];
    const selected = classes.find(classe => classe.id === this.selectedClasseId());
    return selected ?? this.defaultClasse(classes);
  });

  /** Classes qui ont réellement des élèves ou des créneaux, pour l'emploi du temps. */
  readonly classesWithData = computed<ClasseDetail[]>(() =>
    (this.data()?.classesDetail ?? []).filter(classe => classe.eleves.length > 0 || classe.cours.length > 0),
  );

  readonly selectedBulletinEleveId = signal<number | null>(null);
  readonly selectedEnfantId = signal<number | null>(null);
  readonly selectedAdminEleveId = signal<number | null>(null);

  readonly selectedEnfant = computed<EleveInfo | null>(() => {
    const enfants = this.data()?.enfants ?? [];
    const selected = enfants.find(enfant => enfant.id === this.selectedEnfantId());
    return selected ?? this.firstOrNull(enfants);
  });

  readonly adminEleve = computed<EleveInfo | null>(() => {
    const eleves = this.data()?.eleves ?? [];
    const selected = eleves.find(eleve => eleve.id === this.selectedAdminEleveId());
    return selected ?? this.firstOrNull(eleves);
  });

  readonly teacherBulletin = computed<BulletinInfo | null>(() => {
    const eleves = this.selectedClasse()?.eleves ?? [];
    const eleve = eleves.find(item => item.id === this.selectedBulletinEleveId()) ?? this.firstOrNull(eleves);
    return this.bulletinOf(eleve?.id);
  });

  readonly ownClasses = computed<ClasseDetail[]>(() => {
    const eleve = this.data()?.eleve;
    if (!eleve) {
      return [];
    }
    return (this.data()?.classesDetail ?? []).filter(classe => classe.eleves.some(item => item.id === eleve.id));
  });

  readonly enfantClasses = computed<ClasseDetail[]>(() => {
    const enfant = this.selectedEnfant();
    if (!enfant) {
      return [];
    }
    return (this.data()?.classesDetail ?? []).filter(classe => classe.eleves.some(item => item.id === enfant.id));
  });

  readonly ownBulletin = computed<BulletinInfo | null>(() => this.bulletinOf(this.data()?.eleve?.id));
  readonly enfantBulletin = computed<BulletinInfo | null>(() => this.bulletinOf(this.selectedEnfant()?.id));
  readonly enfantPaiements = computed<PaiementEleve | null>(() => this.paiementsOf(this.selectedEnfant()?.id));
  readonly adminBulletin = computed<BulletinInfo | null>(() => this.bulletinOf(this.adminEleve()?.id));
  readonly adminPaiements = computed<PaiementEleve | null>(() => this.paiementsOf(this.adminEleve()?.id));

  readonly noteMeta = inject(FormBuilder).group({
    typenote: inject(FormBuilder).nonNullable.control('Devoir'),
    datenote: inject(FormBuilder).nonNullable.control(this.today()),
    semestre: inject(FormBuilder).nonNullable.control(1),
  });

  readonly noteValues = signal<Record<number, string>>({});
  readonly savingEleveId = signal<number | null>(null);
  readonly feedback = signal<NoteFeedback | null>(null);

  private readonly monEspaceService = inject(MonEspaceService);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.monEspaceService.load().subscribe({
      next: data => {
        this.applyData(data);
        this.loading.set(false);
      },
      error: () => {
        this.loadError.set(true);
        this.loading.set(false);
      },
    });
  }

  selectClasse(value: string | number): void {
    const id = Number(value);
    this.selectedClasseId.set(id);
    const classe = this.data()?.classesDetail.find(item => item.id === id);
    this.selectedBulletinEleveId.set(this.firstOrNull(classe?.eleves ?? [])?.id ?? null);
    this.noteValues.set({});
    this.feedback.set(null);
  }

  selectBulletinEleve(value: string | number): void {
    this.selectedBulletinEleveId.set(Number(value));
  }

  selectEnfant(value: string | number): void {
    this.selectedEnfantId.set(Number(value));
  }

  selectAdminEleve(value: string | number): void {
    this.selectedAdminEleveId.set(Number(value));
  }

  openBulletin(eleveId: number): void {
    this.selectedBulletinEleveId.set(eleveId);
    document.getElementById('bulletin-title')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  noteValue(eleveId: number): string {
    return this.noteValues()[eleveId] ?? '';
  }

  setNoteValue(eleveId: number, value: string): void {
    this.noteValues.update(values => ({ ...values, [eleveId]: value }));
  }

  saveNote(eleve: EleveInfo): void {
    this.feedback.set(null);
    const raw = (this.noteValues()[eleve.id] ?? '').trim().replace(',', '.');
    const valeur = Number(raw);
    if (raw === '' || Number.isNaN(valeur) || valeur < 0 || valeur > 20) {
      this.feedback.set({ eleveId: eleve.id, type: 'error' });
      return;
    }

    const meta = this.noteMeta.getRawValue();
    this.savingEleveId.set(eleve.id);
    this.monEspaceService
      .createNote({
        eleveId: eleve.id,
        valeur,
        typenote: meta.typenote,
        datenote: meta.datenote,
        semestre: meta.semestre,
      })
      .subscribe({
        next: () => {
          this.savingEleveId.set(null);
          this.feedback.set({ eleveId: eleve.id, type: 'success' });
          this.noteValues.update(values => ({ ...values, [eleve.id]: '' }));
          this.refresh();
        },
        error: () => {
          this.savingEleveId.set(null);
          this.feedback.set({ eleveId: eleve.id, type: 'error' });
        },
      });
  }

  bulletinOf(eleveId?: number | null): BulletinInfo | null {
    if (eleveId === null || eleveId === undefined) {
      return null;
    }
    return (this.data()?.bulletins ?? []).find(bulletin => bulletin.eleve.id === eleveId) ?? null;
  }

  paiementsOf(eleveId?: number | null): PaiementEleve | null {
    if (eleveId === null || eleveId === undefined) {
      return null;
    }
    return (this.data()?.paiementsParEleve ?? []).find(group => group.eleve.id === eleveId) ?? null;
  }

  formatDate(value?: string | null): string {
    if (!value) {
      return '—';
    }
    const [year, month, day] = value.split('-');
    return day && month && year ? `${day}/${month}/${year}` : value;
  }

  formatMoney(value?: number | null): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return `${new Intl.NumberFormat('fr-FR').format(value)} FCFA`;
  }

  private applyData(data: MonEspaceData): void {
    this.data.set(data);

    const classes = data.classesDetail;
    if (!classes.some(classe => classe.id === this.selectedClasseId())) {
      this.selectedClasseId.set(this.defaultClasse(classes)?.id ?? null);
    }
    const classe = classes.find(item => item.id === this.selectedClasseId()) ?? this.defaultClasse(classes);
    if (!classe?.eleves.some(eleve => eleve.id === this.selectedBulletinEleveId())) {
      this.selectedBulletinEleveId.set(this.firstOrNull(classe?.eleves ?? [])?.id ?? null);
    }

    if (!data.enfants.some(enfant => enfant.id === this.selectedEnfantId())) {
      this.selectedEnfantId.set(this.firstOrNull(data.enfants)?.id ?? null);
    }
    if (!data.eleves.some(eleve => eleve.id === this.selectedAdminEleveId())) {
      this.selectedAdminEleveId.set(this.firstOrNull(data.eleves)?.id ?? null);
    }
  }

  private refresh(): void {
    this.monEspaceService.load().subscribe({ next: data => this.applyData(data) });
  }

  private defaultClasse(classes: readonly ClasseDetail[]): ClasseDetail | null {
    return (
      classes.find(classe => classe.eleves.length > 0 && classe.cours.length > 0) ??
      classes.find(classe => classe.eleves.length > 0) ??
      classes.find(classe => classe.cours.length > 0) ??
      this.firstOrNull(classes)
    );
  }

  private firstOrNull<T>(items: readonly T[]): T | null {
    for (const item of items) {
      return item;
    }
    return null;
  }

  private hasRole(role: string): boolean {
    return this.data()?.roles.includes(role) ?? false;
  }

  private roleKey(role: string): string {
    const keys: Record<string, string> = {
      ROLE_ADMIN: 'monEspace.roles.admin',
      ROLE_PROFESSEUR: 'monEspace.roles.professeur',
      ROLE_ELEVE: 'monEspace.roles.eleve',
      ROLE_PARENT: 'monEspace.roles.parent',
    };
    return keys[role] ?? 'monEspace.roles.user';
  }

  private today(): string {
    return new Date().toISOString().slice(0, 10);
  }
}
