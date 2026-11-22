import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { BulletinPdfService } from './bulletin-pdf.service';

describe('BulletinPdfService', () => {
  let service: BulletinPdfService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    service = TestBed.inject(BulletinPdfService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should download a bulletin PDF', () => {
    let blob: Blob | null = null;
    service.telecharger(7, 1).subscribe(response => (blob = response));

    const req = httpMock.expectOne(
      request =>
        request.url.endsWith('api/bulletins/pdf') && request.params.get('eleveId') === '7' && request.params.get('semestre') === '1',
    );
    expect(req.request.method).toBe('GET');
    req.flush(new Blob(['pdf']));

    expect(blob).not.toBeNull();
  });
});
