import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faCheck, faEye, faFileAlt, faPencilAlt, faPrint, faSync, faTimes } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';

import { Bulletin } from './bulletin';

describe('Bulletin consultation component', () => {
  let httpMock: HttpTestingController;
  let comp: Bulletin;
  let fixture: ComponentFixture<Bulletin>;

  const espace = {
    login: 'admin',
    roles: ['ROLE_ADMIN'],
    enfants: [],
    classes: [],
    eleves: [],
    notes: [],
    paiements: [],
    emploiDuTemps: [],
    absences: [],
    classesDetail: [
      {
        id: 1,
        nomclasse: '6ème A',
        matieres: [],
        eleves: [{ id: 1, matricule: 'EDS121292', prenom: 'Doudou', nom: 'Sene' }],
        effectif: 1,
        cours: [],
      },
    ],
    paiementsParEleve: [],
    publications: [],
    bulletins: [
      {
        eleve: { id: 1, matricule: 'EDS121292', prenom: 'Doudou', nom: 'Sene' },
        semestres: [{ semestre: 1, notes: [], moyenne: 15.29, appreciation: 'TRES_BIEN', matieres: [] }],
        moyenne: 15.29,
        nombreNotes: 4,
      },
    ],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [provideHttpClientTesting()],
    });

    TestBed.inject(FaIconLibrary).addIcons(faCheck, faEye, faFileAlt, faPencilAlt, faPrint, faSync, faTimes);
    fixture = TestBed.createComponent(Bulletin);
    comp = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    TestBed.resetTestingModule();
    httpMock.verify();
  });

  it('loads the computed bulletins of the class', () => {
    fixture.detectChanges();
    httpMock.expectOne(request => request.method === 'GET' && request.url.includes('api/mon-espace')).flush(espace);

    expect(comp.loading()).toEqual(false);
    expect(comp.classes().length).toEqual(1);
    expect(comp.rows().length).toEqual(1);
    expect(comp.rows()[0].bulletin?.moyenne).toEqual(15.29);
    expect(comp.bulletinsDisponibles()).toEqual(1);
  });

  it('formats averages with two decimals', () => {
    expect(comp.formatAverage(15.29)).toEqual('15.29');
    expect(comp.formatAverage(null)).toEqual('—');
  });

  it('separates homework grades in chronological order', () => {
    const semestre = {
      semestre: 1,
      notes: [
        { id: 1, matiereId: 10, typenote: 'Devoir', valeur: 17, datenote: '2026-10-01' },
        { id: 2, matiereId: 10, typenote: 'Composition', valeur: 20, datenote: '2026-10-05' },
        { id: 3, matiereId: 10, typenote: 'Devoir', valeur: 19, datenote: '2026-10-03' },
      ],
      moyenne: 19,
      matieres: [],
    };

    const devoirs = comp.notesDevoir(semestre as never, 10);
    expect(devoirs.map(note => note.valeur)).toEqual([17, 19]);
    expect(comp.noteValeur(devoirs, 0)).toEqual('17.00');
    expect(comp.noteValeur(devoirs, 2)).toEqual('—');
  });
});
