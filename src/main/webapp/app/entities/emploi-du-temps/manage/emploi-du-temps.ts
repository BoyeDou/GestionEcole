import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { forkJoin } from 'rxjs';

import {
  ClasseMatiereOption,
  ClasseOption,
  Creneau,
  EmploiDuTemps,
  EmploiDuTempsEnseignant,
  EmploiDuTempsRequest,
} from '../emploi-du-temps.model';
import { EmploiDuTempsService } from '../emploi-du-temps.service';

const JOURS = ['lundi', 'mardi', 'mercredi', 'jeudi', 'vendredi', 'samedi'] as const;
type Jour = (typeof JOURS)[number];

@Component({
  selector: 'jhi-emploi-du-temps',
  templateUrl: './emploi-du-temps.html',
  styleUrl: './emploi-du-temps.scss',
  imports: [ReactiveFormsModule, FontAwesomeModule, TranslateModule],
})
export default class EmploiDuTempsManagement implements OnInit {
  readonly jours = JOURS;

  readonly classes = signal<ClasseOption[]>([]);
  readonly enseignants = signal<EmploiDuTempsEnseignant[]>([]);
  readonly emplois = signal<EmploiDuTemps[]>([]);
  readonly selectedClasseId = signal<number | null>(null);

  readonly loading = signal(true);
  readonly loadError = signal(false);
  readonly saving = signal(false);
  readonly deletingId = signal<number | null>(null);
  readonly formOpen = signal(false);
  readonly formError = signal<string | null>(null);
  readonly feedback = signal<string | null>(null);

  readonly form = inject(FormBuilder).group({
    id: inject(FormBuilder).control<number | null>(null),
    jour: inject(FormBuilder).nonNullable.control<Jour>('lundi'),
    heureDebut: inject(FormBuilder).nonNullable.control('08:00'),
    heureFin: inject(FormBuilder).nonNullable.control('10:00'),
    matiereId: inject(FormBuilder).control<number | null>(null),
    enseignantId: inject(FormBuilder).control<number | null>(null),
    salle: inject(FormBuilder).nonNullable.control(''),
  });

  readonly selectedClasse = computed<ClasseOption | null>(
    () => this.classes().find(classe => classe.id === this.selectedClasseId()) ?? this.premier(this.classes()) ?? null,
  );

  readonly matieresClasse = computed<ClasseMatiereOption[]>(() =>
    [...(this.selectedClasse()?.matieres ?? [])].sort((a, b) =>
      (a.nommatiere ?? '').localeCompare(b.nommatiere ?? '', 'fr', { sensitivity: 'base' }),
    ),
  );

  readonly emploisClasse = computed<EmploiDuTemps[]>(() =>
    this.emplois().filter(emploi => emploi.classe?.id === this.selectedClasse()?.id),
  );

  /** Creneaux horaires de la classe, tries, pour construire la grille. */
  readonly creneaux = computed<Creneau[]>(() => {
    const creneaux = new Map<string, Creneau>();
    for (const emploi of this.emploisClasse()) {
      const debut = this.normaliserHeure(emploi.heureDebut);
      const fin = this.normaliserHeure(emploi.heureFin);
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

  readonly numberEmplois = computed(() => this.emploisClasse().length);

  private readonly service = inject(EmploiDuTempsService);
  private readonly translateService = inject(TranslateService);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    forkJoin({
      classes: this.service.listClasses(),
      enseignants: this.service.listEnseignants(),
      emplois: this.service.list(),
    }).subscribe({
      next: ({ classes, enseignants, emplois }) => {
        this.classes.set(classes);
        this.enseignants.set([...enseignants].sort((a, b) => this.nomComplet(a).localeCompare(this.nomComplet(b), 'fr')));
        this.emplois.set(emplois);
        if (!classes.some(classe => classe.id === this.selectedClasseId())) {
          this.selectedClasseId.set(classes[0]?.id ?? null);
        }
        this.loading.set(false);
      },
      error: () => {
        this.loadError.set(true);
        this.loading.set(false);
      },
    });
  }

  selectClasse(value: string | number): void {
    this.selectedClasseId.set(Number(value));
    this.formOpen.set(false);
    this.formError.set(null);
    this.feedback.set(null);
  }

  coursPour(jour: string, creneau: Creneau): EmploiDuTemps[] {
    const jourNormalise = this.normaliserTexte(jour);
    return this.emploisClasse().filter(
      emploi =>
        this.normaliserTexte(emploi.jour) === jourNormalise &&
        this.normaliserHeure(emploi.heureDebut) === creneau.debut &&
        this.normaliserHeure(emploi.heureFin) === creneau.fin,
    );
  }

  startCreate(jour: Jour = 'lundi', creneau?: Creneau): void {
    const matiere = this.premier(this.matieresClasse());
    this.formError.set(null);
    this.feedback.set(null);
    this.form.patchValue({
      id: null,
      jour,
      heureDebut: creneau?.debut ?? '08:00',
      heureFin: creneau?.fin ?? '10:00',
      matiereId: matiere?.id ?? null,
      enseignantId: matiere?.enseignantId ?? null,
      salle: '',
    });
    this.formOpen.set(true);
  }

  startEdit(emploi: EmploiDuTemps): void {
    this.formError.set(null);
    this.feedback.set(null);
    this.form.patchValue({
      id: emploi.id,
      jour: this.jourNormalise(emploi.jour),
      heureDebut: this.normaliserHeure(emploi.heureDebut) || '08:00',
      heureFin: this.normaliserHeure(emploi.heureFin) || '10:00',
      matiereId: emploi.matiere?.id ?? null,
      enseignantId: emploi.enseignant?.id ?? null,
      salle: emploi.salle ?? '',
    });
    this.formOpen.set(true);
  }

  /** Pre-selectionne l'enseignant affecte a la matiere choisie. */
  onMatiereChange(): void {
    const matiere = this.matieresClasse().find(item => item.id === this.form.controls.matiereId.value);
    this.form.controls.enseignantId.setValue(matiere?.enseignantId ?? null);
  }

  cancel(): void {
    this.formOpen.set(false);
    this.formError.set(null);
  }

  save(): void {
    const value = this.form.getRawValue();
    const classe = this.selectedClasse();
    if (!value.matiereId || !classe) {
      this.formError.set('emploiDuTemps.errors.required');
      return;
    }
    if (!value.heureDebut || !value.heureFin) {
      this.formError.set('emploiDuTemps.errors.required');
      return;
    }
    if (value.heureFin <= value.heureDebut) {
      this.formError.set('emploiDuTemps.errors.order');
      return;
    }

    const request: EmploiDuTempsRequest = {
      jour: value.jour,
      heureDebut: value.heureDebut,
      heureFin: value.heureFin,
      salle: value.salle.trim() === '' ? null : value.salle.trim(),
      matiereId: value.matiereId,
      classeId: classe.id,
      enseignantId: value.enseignantId,
    };

    this.saving.set(true);
    this.formError.set(null);
    const action = value.id === null ? this.service.create(request) : this.service.update(value.id, request);
    action.subscribe({
      next: () => {
        this.saving.set(false);
        this.formOpen.set(false);
        this.feedback.set('emploiDuTemps.saved');
        this.reloadEmplois();
      },
      error: () => {
        this.saving.set(false);
        this.formError.set('emploiDuTemps.errors.save');
      },
    });
  }

  remove(emploi: EmploiDuTemps): void {
    if (!window.confirm(this.translateService.instant('emploiDuTemps.deleteConfirm'))) {
      return;
    }
    this.feedback.set(null);
    this.deletingId.set(emploi.id);
    this.service.delete(emploi.id).subscribe({
      next: () => {
        this.deletingId.set(null);
        this.feedback.set('emploiDuTemps.deleted');
        this.reloadEmplois();
      },
      error: () => {
        this.deletingId.set(null);
        this.formError.set('emploiDuTemps.errors.delete');
      },
    });
  }

  nomEnseignant(emploi: EmploiDuTemps): string {
    return emploi.enseignant ? this.nomComplet(emploi.enseignant) : '';
  }

  nomComplet(enseignant: EmploiDuTempsEnseignant): string {
    const nom = `${enseignant.prenom ?? ''} ${enseignant.nom ?? ''}`.trim();
    return nom === '' ? (enseignant.matricule ?? '—') : nom;
  }

  formatHeure(value: string): string {
    const [heures, minutes = '00'] = value.split(':');
    return minutes === '00' ? `${Number(heures)}H` : `${Number(heures)}H${minutes}`;
  }

  private reloadEmplois(): void {
    this.service.list().subscribe({ next: emplois => this.emplois.set(emplois) });
  }

  private premier<T>(items: readonly T[]): T | undefined {
    return items.length > 0 ? items[0] : undefined;
  }

  private jourNormalise(value?: string | null): Jour {
    const normalise = this.normaliserTexte(value);
    return JOURS.find(jour => jour === normalise) ?? 'lundi';
  }

  private normaliserTexte(value?: string | null): string {
    return (value ?? '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .trim()
      .toLowerCase();
  }

  private normaliserHeure(value?: string | null): string {
    if (!value) {
      return '';
    }
    const [heures, minutes = '00'] = value.trim().split(':');
    return `${heures.padStart(2, '0')}:${minutes.padStart(2, '0')}`;
  }
}
