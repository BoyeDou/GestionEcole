import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IParent, NewParent } from '../parent.model';
import { ParentService } from '../service/parent.service';

@Component({
  selector: 'jhi-parent-update',
  templateUrl: './parent-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ParentUpdate implements OnInit {
  readonly isSaving = signal(false);

  protected readonly parentService = inject(ParentService);
  protected readonly activatedRoute = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly editForm = this.fb.nonNullable.group({
    id: this.fb.control<number | null>(null),
    prenom: ['', [Validators.required]],
    nom: ['', [Validators.required]],
    telephone: ['', [Validators.required, Validators.pattern(/^\d{9}$/)]],
  });

  private parent: IParent | null = null;

  ngOnInit(): void {
    this.activatedRoute.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.parentService.find(Number(id)).subscribe({
          next: parent => {
            this.parent = parent;
            this.editForm.patchValue({
              id: parent.id,
              prenom: parent.prenom ?? '',
              nom: parent.nom ?? '',
              telephone: parent.telephone ?? '',
            });
          },
        });
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    if (this.editForm.invalid) {
      return;
    }
    const values = this.editForm.getRawValue();
    const parent: NewParent | IParent =
      values.id === null
        ? { id: null, prenom: values.prenom, nom: values.nom, telephone: values.telephone }
        : { id: values.id, prenom: values.prenom, nom: values.nom, telephone: values.telephone };

    this.isSaving.set(true);
    const request: Observable<IParent> =
      values.id === null ? this.parentService.create(parent as NewParent) : this.parentService.update(parent as IParent);
    request.pipe(finalize(() => this.isSaving.set(false))).subscribe({
      next: () => this.previousState(),
    });
  }

  get isEdit(): boolean {
    return this.parent !== null;
  }
}
