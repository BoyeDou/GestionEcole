import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { MonEspaceService } from './mon-espace.service';

describe('MonEspaceService', () => {
  let service: MonEspaceService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(MonEspaceService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should justify an absence', () => {
    let justified = false;
    service.justifierAbsence(12, 'Maladie').subscribe(() => (justified = true));

    const req = httpMock.expectOne(request => request.url.endsWith('/absences/12/justifier'));
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ motif: 'Maladie' });
    req.flush({ id: 12, justifiee: true, motifJustification: 'Maladie' });

    expect(justified).toBe(true);
  });
});
