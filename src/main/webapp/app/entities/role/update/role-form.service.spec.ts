import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../role.test-samples';

import { RoleFormService } from './role-form.service';

describe('Role Form Service', () => {
  let service: RoleFormService;

  beforeEach(() => {
    service = TestBed.inject(RoleFormService);
  });

  describe('Service methods', () => {
    describe('createRoleFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createRoleFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nomrole: expect.any(Object),
          }),
        );
      });

      it('passing IRole should create a new form with FormGroup', () => {
        const formGroup = service.createRoleFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nomrole: expect.any(Object),
          }),
        );
      });
    });

    describe('getRole', () => {
      it('should return NewRole for default Role initial value', () => {
        const formGroup = service.createRoleFormGroup(sampleWithNewData);

        const role = service.getRole(formGroup);

        expect(role).toMatchObject(sampleWithNewData);
      });

      it('should return NewRole for empty Role initial value', () => {
        const formGroup = service.createRoleFormGroup();

        const role = service.getRole(formGroup);

        expect(role).toMatchObject({});
      });

      it('should return IRole', () => {
        const formGroup = service.createRoleFormGroup(sampleWithRequiredData);

        const role = service.getRole(formGroup);

        expect(role).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IRole should not enable id FormControl', () => {
        const formGroup = service.createRoleFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewRole should disable id FormControl', () => {
        const formGroup = service.createRoleFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
