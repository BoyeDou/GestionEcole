import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../bulletin.test-samples';

import { BulletinFormService } from './bulletin-form.service';

describe('Bulletin Form Service', () => {
  let service: BulletinFormService;

  beforeEach(() => {
    service = TestBed.inject(BulletinFormService);
  });

  describe('Service methods', () => {
    describe('createBulletinFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createBulletinFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            semestre: expect.any(Object),
            moyenne: expect.any(Object),
            rang: expect.any(Object),
            appreciation: expect.any(Object),
            eleve: expect.any(Object),
          }),
        );
      });

      it('passing IBulletin should create a new form with FormGroup', () => {
        const formGroup = service.createBulletinFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            semestre: expect.any(Object),
            moyenne: expect.any(Object),
            rang: expect.any(Object),
            appreciation: expect.any(Object),
            eleve: expect.any(Object),
          }),
        );
      });
    });

    describe('getBulletin', () => {
      it('should return NewBulletin for default Bulletin initial value', () => {
        const formGroup = service.createBulletinFormGroup(sampleWithNewData);

        const bulletin = service.getBulletin(formGroup);

        expect(bulletin).toMatchObject(sampleWithNewData);
      });

      it('should return NewBulletin for empty Bulletin initial value', () => {
        const formGroup = service.createBulletinFormGroup();

        const bulletin = service.getBulletin(formGroup);

        expect(bulletin).toMatchObject({});
      });

      it('should return IBulletin', () => {
        const formGroup = service.createBulletinFormGroup(sampleWithRequiredData);

        const bulletin = service.getBulletin(formGroup);

        expect(bulletin).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IBulletin should not enable id FormControl', () => {
        const formGroup = service.createBulletinFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewBulletin should disable id FormControl', () => {
        const formGroup = service.createBulletinFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
