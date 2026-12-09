import { AfterViewInit, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { TranslateModule } from '@ngx-translate/core';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { PasswordResetInitService } from './password-reset-init.service';

@Component({
  selector: 'jhi-password-reset-init',
  imports: [TranslateDirective, TranslateModule, AlertError, ReactiveFormsModule],
  templateUrl: './password-reset-init.html',
})
export default class PasswordResetInit implements AfterViewInit {
  email = viewChild.required<ElementRef>('email');

  readonly success = signal(false);
  resetRequestForm;

  private readonly passwordResetInitService = inject(PasswordResetInitService);
  private readonly fb = inject(FormBuilder);

  constructor() {
    this.resetRequestForm = this.fb.group({
      email: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(254), Validators.email]],
      etablissementCode: [''],
    });
  }

  ngAfterViewInit(): void {
    this.email().nativeElement.focus();
  }

  requestReset(): void {
    const { email, etablissementCode } = this.resetRequestForm.getRawValue();
    const code = etablissementCode?.trim() ?? '';
    this.passwordResetInitService.save(email ?? '', code === '' ? null : code).subscribe({
      next: () => this.success.set(true),
      error() {
        // Ignore error
      },
    });
  }
}
