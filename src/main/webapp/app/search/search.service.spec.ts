import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { SearchResponse } from './search.model';
import { SearchService } from './search.service';

const sample: SearchResponse = {
  resultats: [{ type: 'ELEVE', id: 1, libelle: 'Awa Test', detail: 'E001', lien: '/eleve/1/view' }],
};

describe('SearchService', () => {
  let service: SearchService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(SearchService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should search entities', () => {
    let result: SearchResponse | null = null;
    service.search('awa').subscribe(response => (result = response));

    const req = httpMock.expectOne(request => request.url.endsWith('api/search') && request.params.get('q') === 'awa');
    expect(req.request.method).toBe('GET');
    req.flush(sample);

    expect(result).toEqual(sample);
  });
});
