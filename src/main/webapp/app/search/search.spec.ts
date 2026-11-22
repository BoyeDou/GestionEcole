import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faSearch } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it } from 'vitest';

import Search from './search';
import { SearchService } from './search.service';

const sample = {
  resultats: [{ type: 'ELEVE', id: 1, libelle: 'Awa Test', detail: 'E001', lien: '/eleve/1/view' }],
};

describe('Search Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Search, TranslateModule.forRoot()],
      providers: [
        provideRouter([]),
        { provide: SearchService, useValue: { search: () => of(sample) } },
        {
          provide: ActivatedRoute,
          useValue: { queryParamMap: of(convertToParamMap({ q: 'awa' })) },
        },
      ],
    }).compileComponents();

    TestBed.inject(FaIconLibrary).addIcons(faSearch);
  });

  it('should load results from the query parameter', () => {
    const fixture = TestBed.createComponent(Search);
    fixture.detectChanges();

    expect(fixture.componentInstance.resultats()).toEqual(sample.resultats);
    expect(fixture.componentInstance.searched()).toBe(true);
  });

  it('should label result types', () => {
    const fixture = TestBed.createComponent(Search);
    const component = fixture.componentInstance;

    expect(component.typeLabel('ELEVE')).toBe('Élève');
    expect(component.typeLabel('PARENT')).toBe('Parent');
    expect(component.typeLabel('CLASSE')).toBe('Classe');
    expect(component.typeLabel('ENSEIGNANT')).toBe('Enseignant');
  });
});
