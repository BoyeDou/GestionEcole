import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vitest } from 'vitest';

import { AccountService } from 'app/core/auth/account.service';

import Annonces from './annonces';
import { AnnonceService } from './annonce.service';

describe('Annonces Component', () => {
  const annonce = {
    id: 1,
    titre: 'Rentrée',
    contenu: 'La rentrée est fixée au 1er octobre.',
    auteurLogin: 'admin',
    dateCreation: '2026-11-27T10:00:00Z',
    epinglee: true,
    archive: false,
    roles: ['ROLE_ELEVE'],
    classes: [{ id: 3, nom: '6e A' }],
  };
  const service = {
    list: () => of([annonce]),
    listAdmin: () => of([annonce]),
    create: vitest.fn(() => of(annonce)),
    update: vitest.fn(() => of(annonce)),
    archive: vitest.fn(() => of({})),
    classes: () => of([{ id: 3, nomclasse: '6e A' }]),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Annonces, TranslateModule.forRoot()],
      providers: [
        { provide: AnnonceService, useValue: service },
        { provide: AccountService, useValue: { account: signal({ authorities: ['ROLE_ADMIN'] }) } },
      ],
    }).compileComponents();
  });

  function creer(): Annonces {
    const fixture = TestBed.createComponent(Annonces);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('devrait charger les annonces et les classes pour un gestionnaire', () => {
    const comp = creer();

    expect(comp.canManage()).toBe(true);
    expect(comp.annonces().length).toBe(1);
    expect(comp.classes().length).toBe(1);
  });

  it('devrait creer une annonce ciblee', () => {
    const comp = creer();
    comp.titre.set('Nouvelle annonce');
    comp.contenu.set('Contenu de test');
    comp.roles.set(['ROLE_ELEVE']);
    comp.classeIds.set([3]);

    comp.save();

    expect(service.create).toHaveBeenCalled();
    expect(comp.showForm()).toBe(false);
  });

  it('devrait selectionner un role et une classe', () => {
    const comp = creer();

    comp.toggleRole('ROLE_PROFESSEUR');
    comp.toggleClasse(3);

    expect(comp.isRoleSelected('ROLE_PROFESSEUR')).toBe(true);
    expect(comp.isClasseSelected(3)).toBe(true);
  });
});
