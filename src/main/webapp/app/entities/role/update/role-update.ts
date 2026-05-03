import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IRole } from '../role.model';
import { RoleService } from '../service/role.service';

import { RoleFormGroup, RoleFormService } from './role-form.service';

@Component({
  selector: 'jhi-role-update',
  templateUrl: './role-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class RoleUpdate implements OnInit {
  readonly isSaving = signal(false);
  role: IRole | null = null;

  protected roleService = inject(RoleService);
  protected roleFormService = inject(RoleFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: RoleFormGroup = this.roleFormService.createRoleFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ role }) => {
      this.role = role;
      if (role) {
        this.updateForm(role);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const role = this.roleFormService.getRole(this.editForm);
    if (role.id === null) {
      this.subscribeToSaveResponse(this.roleService.create(role));
    } else {
      this.subscribeToSaveResponse(this.roleService.update(role));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IRole | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(role: IRole): void {
    this.role = role;
    this.roleFormService.resetForm(this.editForm, role);
  }
}
