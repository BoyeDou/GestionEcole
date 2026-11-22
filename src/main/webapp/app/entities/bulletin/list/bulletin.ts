import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

import {
  BulletinInfo,
  BulletinSemestre,
  ClasseDetail,
  EleveInfo,
  MonEspace as MonEspaceData,
  NoteInfo,
  PublicationSemestre,
} from 'app/mon-espace/mon-espace.model';
import { MonEspaceService } from 'app/mon-espace/mon-espace.service';
import { downloadBlob } from 'app/shared/util/download';

import { BulletinAppreciationService } from '../service/bulletin-appreciation.service';
import { BulletinPdfService } from '../service/bulletin-pdf.service';
import { BulletinPublicationService } from '../service/bulletin-publication.service';

interface BulletinRow {
  eleve: EleveInfo;
  bulletin: BulletinInfo | null;
}

interface EditionAppreciation {
  eleveId: number;
  semestre: number;
}

const APPRECIATION_KEYS: Record<string, string> = {
  EXCELLENT: 'monEspace.bulletin.appreciation.excellent',
  TRES_BIEN: 'monEspace.bulletin.appreciation.tresBien',
  BIEN: 'monEspace.bulletin.appreciation.bien',
  ASSEZ_BIEN: 'monEspace.bulletin.appreciation.assezBien',
  INSUFFISANT: 'monEspace.bulletin.appreciation.insuffisant',
};

const PRINT_STYLES = `
  * { box-sizing: border-box; }
  body { margin: 0; padding: 18px; font-family: "Segoe UI", Arial, sans-serif; color: #16213a; }
  .page-break { page-break-after: always; }
  .bulletin { border: 1px solid #16305c; padding: 22px; margin-bottom: 18px; }
  .entete { display: flex; justify-content: space-between; border-bottom: 3px solid #d9b45a; padding-bottom: 12px; margin-bottom: 14px; }
  .ecole { font-size: 20px; font-weight: 700; color: #16305c; }
  .ecole small { display: block; font-size: 11px; font-weight: 500; color: #6b7890; letter-spacing: 1px; text-transform: uppercase; }
  .titre { text-align: right; }
  .titre strong { display: block; font-size: 18px; text-transform: uppercase; color: #16305c; }
  .titre span { font-size: 11px; color: #6b7890; }
  .eleve { display: flex; flex-wrap: wrap; gap: 10px 28px; padding: 10px 14px; background: #f5f8fc; border-radius: 6px; margin-bottom: 16px; font-size: 12px; }
  .eleve div span { display: block; color: #6b7890; font-size: 10px; text-transform: uppercase; letter-spacing: .5px; }
  .eleve div strong { font-size: 13px; }
  h3 { font-size: 13px; color: #16305c; border-left: 4px solid #d9b45a; padding-left: 8px; margin: 16px 0 8px; }
  table { width: 100%; border-collapse: collapse; font-size: 11px; }
  th, td { border: 1px solid #c9d4e5; padding: 5px 7px; }
  th { background: #16305c; color: #fff; text-align: left; font-size: 10px; text-transform: uppercase; letter-spacing: .4px; }
  td.num, th.num { text-align: right; }
  td.center, th.center { text-align: center; }
  .resume { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; padding: 8px 12px; background: #f5f8fc; border-radius: 6px; font-size: 12px; }
  .resume strong { font-size: 15px; color: #16305c; }
  .pied { display: flex; justify-content: space-between; margin-top: 28px; font-size: 11px; }
  .pied div { width: 45%; border-top: 1px solid #16213a; padding-top: 6px; text-align: center; color: #6b7890; }
  .mention { font-size: 11px; color: #6b7890; margin-top: 4px; }
  @media print {
    body { padding: 0; }
    .bulletin { border: none; padding: 0; }
  }
`;

@Component({
  selector: 'jhi-bulletin',
  templateUrl: './bulletin.html',
  styleUrl: './bulletin.scss',
  imports: [FormsModule, FontAwesomeModule, TranslateModule],
})
export class Bulletin implements OnInit {
  readonly data = signal<MonEspaceData | null>(null);
  readonly loading = signal(true);
  readonly loadError = signal(false);
  readonly selectedClasseId = signal<number | null>(null);
  readonly selectedEleveId = signal<number | null>(null);
  readonly editing = signal<EditionAppreciation | null>(null);
  readonly draft = signal('');
  readonly saving = signal(false);
  readonly feedback = signal<string | null>(null);
  readonly savingPublication = signal<number | null>(null);

  readonly classes = computed<ClasseDetail[]>(() => (this.data()?.classesDetail ?? []).filter(classe => classe.eleves.length > 0));

  readonly selectedClasse = computed<ClasseDetail | null>(() => {
    const classes = this.classes();
    return classes.find(classe => classe.id === this.selectedClasseId()) ?? this.premier(classes) ?? null;
  });

  readonly rows = computed<BulletinRow[]>(() => {
    const bulletins = this.data()?.bulletins ?? [];
    return (this.selectedClasse()?.eleves ?? []).map(eleve => ({
      eleve,
      bulletin: bulletins.find(bulletin => bulletin.eleve.id === eleve.id) ?? null,
    }));
  });

  readonly selectedRow = computed<BulletinRow | null>(() => {
    const rows = this.rows();
    return rows.find(row => row.eleve.id === this.selectedEleveId()) ?? this.premier(rows) ?? null;
  });

  readonly bulletinsDisponibles = computed(() => this.rows().filter(row => (row.bulletin?.nombreNotes ?? 0) > 0).length);

  readonly publications = computed<PublicationSemestre[]>(() => this.data()?.publications ?? []);

  readonly moyenneClasse = computed<number | null>(() => {
    const moyennes = this.rows()
      .map(row => row.bulletin?.moyenne)
      .filter((moyenne): moyenne is number => typeof moyenne === 'number');
    if (moyennes.length === 0) {
      return null;
    }
    return Math.round((moyennes.reduce((total, moyenne) => total + moyenne, 0) / moyennes.length) * 100) / 100;
  });

  private readonly monEspaceService = inject(MonEspaceService);
  private readonly appreciationService = inject(BulletinAppreciationService);
  private readonly publicationService = inject(BulletinPublicationService);
  private readonly pdfService = inject(BulletinPdfService);
  private readonly translateService = inject(TranslateService);

  isPublie(semestre: number): boolean {
    return this.publications().find(publication => publication.semestre === semestre)?.publie ?? false;
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.monEspaceService.load().subscribe({
      next: data => {
        this.data.set(data);
        if (!this.classes().some(classe => classe.id === this.selectedClasseId())) {
          this.selectedClasseId.set(this.classes()[0]?.id ?? null);
        }
        if (!this.rows().some(row => row.eleve.id === this.selectedEleveId())) {
          this.selectedEleveId.set(this.rows()[0]?.eleve.id ?? null);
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
    this.editing.set(null);
    this.feedback.set(null);
    this.selectedEleveId.set(this.rows()[0]?.eleve.id ?? null);
  }

  publier(semestre: number, publie: boolean): void {
    this.savingPublication.set(semestre);
    this.feedback.set(null);
    this.publicationService.setPublication(semestre, publie).subscribe({
      next: () => {
        this.savingPublication.set(null);
        this.feedback.set(publie ? 'bulletinAdmin.publication.published' : 'bulletinAdmin.publication.unpublished');
        this.load();
      },
      error: () => {
        this.savingPublication.set(null);
        this.feedback.set('bulletinAdmin.publication.error');
      },
    });
  }

  selectEleve(row: BulletinRow): void {
    this.selectedEleveId.set(row.eleve.id);
    this.editing.set(null);
    this.feedback.set(null);
    document.getElementById('bulletin-detail')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  moyenneSemestre(row: BulletinRow, semestre: number): number | null {
    return row.bulletin?.semestres.find(item => item.semestre === semestre)?.moyenne ?? null;
  }

  formatAverage(value?: number | null): string {
    return typeof value === 'number' ? value.toFixed(2) : '—';
  }

  notesDevoir(semestre: BulletinSemestre, matiereId: number): NoteInfo[] {
    return semestre.notes
      .filter(note => note.matiereId === matiereId && note.typenote === 'Devoir')
      .sort((a, b) => (a.datenote ?? '').localeCompare(b.datenote ?? '') || a.id - b.id);
  }

  noteValeur(notes: NoteInfo[], index: number): string {
    return this.formatAverage(notes[index]?.valeur ?? null);
  }

  formatRank(value?: number | null): string {
    if (typeof value !== 'number') {
      return '—';
    }
    return value === 1 ? '1er' : `${value}e`;
  }

  appreciationLabel(value?: string | null): string {
    if (!value) {
      return '—';
    }
    const key = APPRECIATION_KEYS[value];
    return key ? String(this.translateService.instant(key)) : value;
  }

  startEdit(row: BulletinRow, semestre: BulletinSemestre): void {
    this.feedback.set(null);
    this.editing.set({ eleveId: row.eleve.id, semestre: semestre.semestre });
    this.draft.set(this.appreciationLabel(semestre.appreciation) === '—' ? '' : this.appreciationLabel(semestre.appreciation));
  }

  isEditing(row: BulletinRow, semestre: BulletinSemestre): boolean {
    const edition = this.editing();
    return edition !== null && edition.eleveId === row.eleve.id && edition.semestre === semestre.semestre;
  }

  cancelEdit(): void {
    this.editing.set(null);
    this.draft.set('');
  }

  saveAppreciation(row: BulletinRow, semestre: BulletinSemestre): void {
    const texte = this.draft().trim();
    this.saving.set(true);
    this.feedback.set(null);
    this.appreciationService
      .save({
        eleveId: row.eleve.id,
        semestre: semestre.semestre,
        moyenne: semestre.moyenne,
        appreciation: texte === '' ? null : texte,
      })
      .subscribe({
        next: () => {
          this.saving.set(false);
          this.editing.set(null);
          this.feedback.set('bulletinAdmin.saved');
          this.load();
        },
        error: () => {
          this.saving.set(false);
          this.feedback.set('bulletinAdmin.saveError');
        },
      });
  }

  printBulletin(row: BulletinRow, semestre?: number): void {
    this.printRows([row], semestre);
  }

  printSemestre(row: BulletinRow, semestre: number): void {
    this.printRows([row], semestre);
  }

  telechargerPdf(row: BulletinRow, semestre: number): void {
    this.pdfService
      .telecharger(row.eleve.id, semestre)
      .subscribe(blob => downloadBlob(blob, `bulletin-${row.eleve.matricule ?? row.eleve.id}-S${semestre}.pdf`));
  }

  printClasse(): void {
    this.printRows(this.rows());
  }

  private printRows(rows: BulletinRow[], semestre?: number): void {
    const imprimables = rows.filter(row => row.bulletin !== null && row.bulletin.nombreNotes > 0);
    if (imprimables.length === 0) {
      this.feedback.set('bulletinAdmin.printNoData');
      return;
    }
    if (semestre !== undefined && imprimables.every(row => !row.bulletin?.semestres.some(item => item.semestre === semestre))) {
      this.feedback.set('bulletinAdmin.printNoData');
      return;
    }

    const contenu = imprimables.map(row => this.bulletinHtml(row, semestre)).join('<div class="page-break"></div>');
    const titre = this.translateService.instant('bulletinAdmin.printTitle');
    const titreComplet =
      semestre === undefined ? titre : `${titre} - ${this.translateService.instant('bulletinAdmin.semester', { number: semestre })}`;
    const html = `<!doctype html><html lang="fr"><head><meta charset="utf-8"><title>${this.escapeHtml(
      String(titreComplet),
    )}</title><style>${PRINT_STYLES}</style></head><body>${contenu}</body></html>`;

    const iframe = document.createElement('iframe');
    iframe.style.cssText = 'position:fixed;right:0;bottom:0;width:0;height:0;border:0;';
    iframe.srcdoc = html;
    iframe.addEventListener('load', () => {
      const fenetre = iframe.contentWindow;
      if (!fenetre) {
        iframe.remove();
        return;
      }
      fenetre.focus();
      fenetre.print();
      setTimeout(() => iframe.remove(), 1500);
    });
    document.body.appendChild(iframe);
  }

  private bulletinHtml(row: BulletinRow, semestreFiltre?: number): string {
    const bulletin = row.bulletin;
    if (!bulletin) {
      return '';
    }
    const classe = this.selectedClasse()?.nomclasse ?? '';
    const semestres = bulletin.semestres
      .filter(semestre => semestreFiltre === undefined || semestre.semestre === semestreFiltre)
      .map(semestre => {
        const matieres = semestre.matieres
          .map(matiere => {
            const devoirs = this.notesDevoir(semestre, matiere.matiereId);
            return `<tr>
              <td>${this.escapeHtml(matiere.nommatiere ?? '')}</td>
              <td class="center">${matiere.coefficient ?? 1}</td>
              <td class="num">${this.noteValeur(devoirs, 0)}</td>
              <td class="num">${this.noteValeur(devoirs, 1)}</td>
              <td class="num">${this.formatAverage(matiere.moyenneDevoir)}</td>
              <td class="num">${this.formatAverage(matiere.moyenneComposition)}</td>
              <td class="num"><strong>${this.formatAverage(matiere.moyenne)}</strong></td>
            </tr>`;
          })
          .join('');
        return `<h3>${this.escapeHtml(this.translateService.instant('bulletinAdmin.semester', { number: semestre.semestre }))}</h3>
          <table>
            <thead><tr>
              <th>${this.escapeHtml(this.translateService.instant('bulletinAdmin.subject'))}</th>
              <th class="center">${this.escapeHtml(this.translateService.instant('bulletinAdmin.coefficient'))}</th>
              <th class="num">${this.escapeHtml(this.translateService.instant('bulletinAdmin.devoir1'))}</th>
              <th class="num">${this.escapeHtml(this.translateService.instant('bulletinAdmin.devoir2'))}</th>
              <th class="num">${this.escapeHtml(this.translateService.instant('bulletinAdmin.devoirAverage'))}</th>
              <th class="num">${this.escapeHtml(this.translateService.instant('bulletinAdmin.composition'))}</th>
              <th class="num">${this.escapeHtml(this.translateService.instant('bulletinAdmin.subjectAverage'))}</th>
            </tr></thead>
            <tbody>${matieres}</tbody>
          </table>
          <div class="resume">
            <span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.average'))}</span>
            <strong>${this.formatAverage(semestre.moyenne)} / 20</strong>
            <span>${this.escapeHtml(this.appreciationLabel(semestre.appreciation))}</span>
          </div>`;
      })
      .join('');

    const eleve = `${row.eleve.prenom ?? ''} ${row.eleve.nom ?? ''}`.trim();
    return `<article class="bulletin">
      <header class="entete">
        <div class="ecole">Dou School<small>Gestion scolaire</small></div>
        <div class="titre"><strong>${this.escapeHtml(this.translateService.instant('bulletinAdmin.printTitle'))}</strong>
          <span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.printDate'))} ${new Date().toLocaleDateString('fr-FR')}</span>
          ${
            semestreFiltre === undefined
              ? ''
              : `<span style="display:block">${this.escapeHtml(
                  this.translateService.instant('bulletinAdmin.semester', { number: semestreFiltre }),
                )}</span>`
          }
        </div>
      </header>
      <div class="eleve">
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.student'))}</span><strong>${this.escapeHtml(eleve)}</strong></div>
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.matricule'))}</span><strong>${this.escapeHtml(row.eleve.matricule ?? '—')}</strong></div>
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.class'))}</span><strong>${this.escapeHtml(classe)}</strong></div>
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.generalAverage'))}</span><strong>${this.formatAverage(bulletin.moyenne)} / 20</strong></div>
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.rank'))}</span><strong>${this.formatRank(bulletin.rang)}</strong></div>
        <div><span>${this.escapeHtml(this.translateService.instant('bulletinAdmin.absences'))}</span><strong>${bulletin.nombreAbsences ?? 0}</strong></div>
      </div>
      ${semestres}
      <p class="mention">${this.escapeHtml(this.translateService.instant('bulletinAdmin.autoGenerated'))}</p>
      <div class="pied">
        <div>${this.escapeHtml(this.translateService.instant('bulletinAdmin.printDirector'))}</div>
        <div>${this.escapeHtml(this.translateService.instant('bulletinAdmin.printParent'))}</div>
      </div>
    </article>`;
  }

  private premier<T>(items: readonly T[]): T | undefined {
    return items.length > 0 ? items[0] : undefined;
  }

  private escapeHtml(value: string): string {
    return value.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }
}
