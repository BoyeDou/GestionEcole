import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { Authority } from 'app/shared/jhipster/constants';
import { TranslateDirective } from 'app/shared/language';

import Bulletin from './bulletin/bulletin';
import {
  AbsenceInfo,
  BulletinInfo,
  ClasseDetail,
  CoursInfo,
  EleveInfo,
  MatiereInfo,
  MonEspace as MonEspaceData,
  NoteInfo,
  NoteRequest,
  NotificationInfo,
  PaiementEleve,
} from './mon-espace.model';
import { MonEspaceService } from './mon-espace.service';
import { NotificationService } from 'app/core/notification/notification.service';

interface NoteFeedback {
  eleveId: number;
  type: 'success' | 'error';
}

interface AbsenceFeedback {
  eleveId: number | null;
  type: 'success' | 'error';
  message: string;
}

interface Creneau {
  debut: string;
  fin: string;
  label: string;
}

const JOURS = ['lundi', 'mardi', 'mercredi', 'jeudi', 'vendredi', 'samedi'] as const;

@Component({
  selector: 'jhi-mon-espace',
  templateUrl: './mon-espace.html',
  styleUrl: './mon-espace.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule, FormsModule, ReactiveFormsModule, Bulletin],
})
export default class MonEspace implements OnInit {
  readonly account = inject(AccountService).account;

  readonly data = signal<MonEspaceData | null>(null);
  readonly loading = signal(true);
  readonly loadError = signal(false);
  readonly notifications = signal<NotificationInfo[]>([]);
  readonly unreadNotifications = computed(() => this.notifications().filter(notification => !notification.lue).length);

  /** Prénom de l'utilisateur connecté, avec le login en repli si le prénom est absent. */
  readonly displayName = computed(() => {
    const firstName = this.account()?.firstName?.trim() ?? '';
    return firstName !== '' ? firstName : (this.data()?.login ?? '');
  });

  /** L'administration et la direction partagent la vue d'ensemble de l'etablissement. */
  readonly isAdmin = computed(() => this.hasRole(Authority.ADMIN) || this.hasRole(Authority.DIRECTION));
  /** Seul l'administrateur gere les comptes et les parametres systeme. */
  readonly isFullAdmin = computed(() => this.hasRole(Authority.ADMIN));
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

  /** Matieres de la classe que le professeur connecte peut reellement noter. */
  readonly matieresEnseignant = computed<MatiereInfo[]>(() => {
    const classe = this.selectedClasse();
    return classe ? this.matieresPourClasse(classe) : [];
  });

  readonly jours = JOURS;

  /** Creneaux horaires de la classe, tries, pour construire la grille de l'emploi du temps. */
  readonly creneauxEmploi = computed<Creneau[]>(() => {
    const creneaux = new Map<string, Creneau>();
    for (const cours of this.selectedClasse()?.cours ?? []) {
      const debut = this.normaliserHeure(cours.heureDebut);
      const fin = this.normaliserHeure(cours.heureFin);
      if (!debut || !fin) {
        continue;
      }
      const cle = `${debut}-${fin}`;
      if (!creneaux.has(cle)) {
        creneaux.set(cle, { debut, fin, label: `${this.formatHeure(debut)} - ${this.formatHeure(fin)}` });
      }
    }
    return [...creneaux.values()].sort((a, b) => a.debut.localeCompare(b.debut));
  });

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
  /** Notes individuelles de l'eleve selectionne dans le suivi administrateur/direction. */
  readonly adminNotes = computed<NoteInfo[]>(() => {
    const eleve = this.adminEleve();
    return eleve ? (this.data()?.notes ?? []).filter(note => note.eleveId === eleve.id) : [];
  });

  /** Absences de l'eleve selectionne dans le suivi administrateur/direction. */
  readonly adminAbsences = computed<AbsenceInfo[]>(() => {
    const eleve = this.adminEleve();
    return eleve ? (this.data()?.absences ?? []).filter(absence => absence.eleveId === eleve.id) : [];
  });

  readonly noteMeta = inject(FormBuilder).group({
    datenote: inject(FormBuilder).nonNullable.control(this.today()),
    semestre: inject(FormBuilder).nonNullable.control(1),
    matiereId: inject(FormBuilder).control<number | null>(null),
  });

  readonly noteDrafts = signal<Record<string, string>>({});
  readonly savingAll = signal(false);
  readonly feedback = signal<NoteFeedback | null>(null);
  readonly notesBulkFeedback = signal<string | null>(null);

  readonly absenceMeta = inject(FormBuilder).group({
    dateabsence: inject(FormBuilder).nonNullable.control(this.today()),
    motif: inject(FormBuilder).nonNullable.control(''),
    nbrheures: inject(FormBuilder).control<number | null>(null),
  });

  readonly savingAbsenceEleveId = signal<number | null>(null);
  readonly deletingAbsenceId = signal<number | null>(null);
  readonly absenceFeedback = signal<AbsenceFeedback | null>(null);
  readonly justificationAbsenceId = signal<number | null>(null);
  readonly justificationMotif = signal('');
  readonly savingJustificationId = signal<number | null>(null);
  readonly justificationFeedback = signal<string | null>(null);

  /** Absences visibles par l'eleve ou le parent connecte. */
  readonly mesAbsences = computed<AbsenceInfo[]>(() => this.data()?.absences ?? []);

  /** Absences des eleves de la classe selectionnee, de la plus recente a la plus ancienne. */
  readonly absencesClasse = computed<AbsenceInfo[]>(() => {
    const eleveIds = new Set((this.selectedClasse()?.eleves ?? []).map(eleve => eleve.id));
    return (this.data()?.absences ?? []).filter(absence => absence.eleveId != null && eleveIds.has(absence.eleveId));
  });

  private readonly monEspaceService = inject(MonEspaceService);
  private readonly notificationService = inject(NotificationService);

  ngOnInit(): void {
    this.load();
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.notificationService.getAll().subscribe({
      next: notifications => this.notifications.set(notifications),
      error: () => this.notifications.set([]),
    });
  }

  markNotificationRead(notification: NotificationInfo): void {
    this.notificationService.markRead(notification.id).subscribe({
      next: () => this.loadNotifications(),
    });
  }

  markAllNotificationsRead(): void {
    this.notificationService.markAllRead().subscribe({
      next: () => this.loadNotifications(),
    });
  }

  formatDateTime(value?: string | null): string {
    if (!value) {
      return '—';
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
  }

  sexeLabel(sexe?: string | null): string {
    if (sexe === 'M' || sexe === 'MASCULIN') {
      return 'Masculin';
    }
    if (sexe === 'F' || sexe === 'FEMININ') {
      return 'Féminin';
    }
    return sexe && sexe.trim() !== '' ? sexe : '—';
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
    this.noteMeta.controls.matiereId.setValue(classe ? (this.matieresPourClasse(classe)[0]?.id ?? null) : null);
    this.noteDrafts.set({});
    this.feedback.set(null);
    this.notesBulkFeedback.set(null);
    this.absenceFeedback.set(null);
  }

  selectEnfant(value: string | number): void {
    this.selectedEnfantId.set(Number(value));
  }

  selectAdminEleve(value: string | number): void {
    this.selectedAdminEleveId.set(Number(value));
  }

  coursPour(jour: string, creneau: Creneau): CoursInfo[] {
    const jourNormalise = this.normaliserTexte(jour);
    return (this.selectedClasse()?.cours ?? []).filter(
      cours =>
        this.normaliserTexte(cours.jour) === jourNormalise &&
        this.normaliserHeure(cours.heureDebut) === creneau.debut &&
        this.normaliserHeure(cours.heureFin) === creneau.fin,
    );
  }

  noteValue(eleveId: number, typenote: string, index = 0): string {
    const key = this.noteDraftKey(eleveId, typenote, index);
    const draft = this.noteDrafts()[key];
    if (draft !== undefined) {
      return draft;
    }
    const existante = this.noteExistante(eleveId, typenote, index);
    return existante?.valeur !== null && existante?.valeur !== undefined ? String(existante.valeur) : '';
  }

  setNoteValue(eleveId: number, typenote: string, index: number, value: string): void {
    this.noteDrafts.update(drafts => ({ ...drafts, [this.noteDraftKey(eleveId, typenote, index)]: value }));
  }

  onNoteMetaChange(): void {
    this.noteDrafts.set({});
    this.feedback.set(null);
    this.notesBulkFeedback.set(null);
  }

  saveAllNotes(): void {
    this.feedback.set(null);
    this.notesBulkFeedback.set(null);
    const classe = this.selectedClasse();
    const meta = this.noteMeta.getRawValue();
    if (!classe || meta.matiereId === null) {
      this.notesBulkFeedback.set('monEspace.teacher.notesErrorAll');
      return;
    }

    const champs: { typenote: string; index: number }[] = [
      { typenote: 'Devoir', index: 0 },
      { typenote: 'Devoir', index: 1 },
      { typenote: 'Composition', index: 0 },
    ];
    const requests: NoteRequest[] = [];
    for (const eleve of classe.eleves ?? []) {
      if (eleve.id === undefined) {
        continue;
      }
      for (const champ of champs) {
        const raw = this.noteValue(eleve.id, champ.typenote, champ.index).trim().replace(',', '.');
        if (raw === '') {
          continue;
        }
        const valeur = Number(raw);
        if (Number.isNaN(valeur) || valeur < 0 || valeur > 20) {
          this.feedback.set({ eleveId: eleve.id, type: 'error' });
          this.notesBulkFeedback.set('monEspace.teacher.notesErrorAll');
          return;
        }
        const existante = this.noteExistante(eleve.id, champ.typenote, champ.index);
        requests.push({
          id: existante?.id ?? null,
          eleveId: eleve.id,
          valeur,
          typenote: champ.typenote,
          datenote: meta.datenote,
          semestre: meta.semestre,
          matiereId: meta.matiereId,
        });
      }
    }

    if (requests.length === 0) {
      this.notesBulkFeedback.set('monEspace.teacher.noNotesToSave');
      return;
    }

    this.savingAll.set(true);
    this.monEspaceService.saveNotes(requests).subscribe({
      next: () => {
        this.savingAll.set(false);
        this.noteDrafts.set({});
        this.notesBulkFeedback.set('monEspace.teacher.notesSavedAll');
        this.refresh();
      },
      error: () => {
        this.savingAll.set(false);
        this.notesBulkFeedback.set('monEspace.teacher.notesErrorAll');
      },
    });
  }

  private noteDraftKey(eleveId: number, typenote: string, index: number): string {
    return `${eleveId}-${typenote}-${index}`;
  }

  private noteExistante(eleveId: number, typenote: string, index: number): NoteInfo | null {
    const meta = this.noteMeta.getRawValue();
    if (meta.matiereId === null) {
      return null;
    }
    const notes = (this.data()?.notes ?? [])
      .filter(
        note =>
          note.eleveId === eleveId && note.matiereId === meta.matiereId && note.semestre === meta.semestre && note.typenote === typenote,
      )
      .sort((a, b) => a.id - b.id);
    return typenote === 'Devoir' ? (notes[index] ?? null) : (notes[0] ?? null);
  }

  saveAbsence(eleve: EleveInfo): void {
    this.absenceFeedback.set(null);
    const meta = this.absenceMeta.getRawValue();
    const nbrheures = meta.nbrheures;
    if (!meta.dateabsence) {
      this.absenceFeedback.set({ eleveId: eleve.id, type: 'error', message: 'monEspace.teacher.absenceDateError' });
      return;
    }
    if (nbrheures !== null && (!Number.isFinite(nbrheures) || nbrheures < 1 || nbrheures > 12)) {
      this.absenceFeedback.set({ eleveId: eleve.id, type: 'error', message: 'monEspace.teacher.absenceHoursError' });
      return;
    }

    this.savingAbsenceEleveId.set(eleve.id);
    this.monEspaceService
      .createAbsence({
        eleveId: eleve.id,
        dateabsence: meta.dateabsence,
        motif: meta.motif.trim() === '' ? null : meta.motif.trim(),
        nbrheures,
      })
      .subscribe({
        next: () => {
          this.savingAbsenceEleveId.set(null);
          this.absenceFeedback.set({ eleveId: eleve.id, type: 'success', message: 'monEspace.teacher.absenceSaved' });
          this.refresh();
        },
        error: () => {
          this.savingAbsenceEleveId.set(null);
          this.absenceFeedback.set({ eleveId: eleve.id, type: 'error', message: 'monEspace.teacher.absenceError' });
        },
      });
  }

  removeAbsence(absence: AbsenceInfo): void {
    this.absenceFeedback.set(null);
    this.deletingAbsenceId.set(absence.id);
    this.monEspaceService.deleteAbsence(absence.id).subscribe({
      next: () => {
        this.deletingAbsenceId.set(null);
        this.absenceFeedback.set({ eleveId: null, type: 'success', message: 'monEspace.teacher.absenceDeleted' });
        this.refresh();
      },
      error: () => {
        this.deletingAbsenceId.set(null);
        this.absenceFeedback.set({ eleveId: null, type: 'error', message: 'monEspace.teacher.absenceDeleteError' });
      },
    });
  }

  startJustification(absence: AbsenceInfo): void {
    this.justificationAbsenceId.set(absence.id);
    this.justificationMotif.set('');
    this.justificationFeedback.set(null);
  }

  cancelJustification(): void {
    this.justificationAbsenceId.set(null);
    this.justificationMotif.set('');
  }

  saveJustification(absence: AbsenceInfo): void {
    const motif = this.justificationMotif().trim();
    if (!motif) {
      this.justificationFeedback.set('monEspace.absenceJustification.motifRequired');
      return;
    }
    this.savingJustificationId.set(absence.id);
    this.monEspaceService.justifierAbsence(absence.id, motif).subscribe({
      next: () => {
        this.savingJustificationId.set(null);
        this.justificationAbsenceId.set(null);
        this.justificationMotif.set('');
        this.justificationFeedback.set('monEspace.absenceJustification.saved');
        this.refresh();
      },
      error: () => {
        this.savingJustificationId.set(null);
        this.justificationFeedback.set('monEspace.absenceJustification.error');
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
    if (!classe?.matieres.some(matiere => matiere.id === this.noteMeta.controls.matiereId.value)) {
      this.noteMeta.controls.matiereId.setValue(classe ? (this.matieresPourClasse(classe)[0]?.id ?? null) : null);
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

  /**
   * Matieres de la classe correspondant a la specialite du professeur connecte.
   * Un professeur ne peut saisir des notes que dans sa matiere de specialite.
   */
  private matieresPourClasse(classe: ClasseDetail): MatiereInfo[] {
    const specialite = this.normaliserSpecialite(this.data()?.enseignant?.specialite);
    if (!specialite) {
      return [];
    }
    return classe.matieres.filter(matiere => this.normaliserSpecialite(matiere.nommatiere) === specialite);
  }

  private normaliserSpecialite(value?: string | null): string {
    return (value ?? '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .trim()
      .toLowerCase();
  }

  private normaliserTexte(value?: string | null): string {
    return this.normaliserSpecialite(value);
  }

  private normaliserHeure(value?: string | null): string {
    if (!value) {
      return '';
    }
    const [heures, minutes = '00'] = value.trim().split(':');
    return `${heures.padStart(2, '0')}:${minutes.padStart(2, '0')}`;
  }

  private formatHeure(value: string): string {
    const [heures, minutes = '00'] = value.split(':');
    return minutes === '00' ? `${Number(heures)}H` : `${Number(heures)}H${minutes}`;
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
      ROLE_DIRECTION: 'monEspace.roles.direction',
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
