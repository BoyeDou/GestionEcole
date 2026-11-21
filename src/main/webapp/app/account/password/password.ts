import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

import PasswordStrengthBar from './password-strength-bar/password-strength-bar';
import { PasswordService } from './password.service';

@Component({
  selector: 'jhi-password',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, PasswordStrengthBar, FontAwesomeModule],
  templateUrl: './password.html',
})
export default class Password {
  readonly doNotMatch = signal(false);
  readonly error = signal(false);
  readonly success = signal(false);
  readonly showCurrentPassword = signal(false);
  readonly showNewPassword = signal(false);
  readonly showConfirmPassword = signal(false);
  readonly account = inject(AccountService).account;
  /** Vrai lorsque le changement est impose par la politique de securite. */
  readonly forcedChange = computed(() => this.account()?.mustChangePassword === true);
  passwordForm = new FormGroup({
    currentPassword: new FormControl('', { nonNullable: true, validators: Validators.required }),
    newPassword: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(12), Validators.maxLength(100)],
    }),
    confirmPassword: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(12), Validators.maxLength(100)],
    }),
    recoveryEmail: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email, Validators.maxLength(254)],
    }),
  });

  private readonly accountService = inject(AccountService);
  private readonly passwordService = inject(PasswordService);
  private readonly router = inject(Router);

  constructor() {
    // Pre-remplit l'adresse de recuperation deja enregistree.
    effect(() => {
      const recoveryEmail = this.account()?.recoveryEmail ?? '';
      const control = this.passwordForm.controls.recoveryEmail;
      if (recoveryEmail && !control.dirty) {
        control.setValue(recoveryEmail);
      }
    });
  }

  changePassword(): void {
    this.error.set(false);
    this.success.set(false);
    this.doNotMatch.set(false);

    const { newPassword, confirmPassword, currentPassword, recoveryEmail } = this.passwordForm.getRawValue();
    if (newPassword === confirmPassword) {
      this.passwordService.save(newPassword, currentPassword, recoveryEmail).subscribe({
        next: () => {
          this.success.set(true);
          if (this.forcedChange()) {
            // Le serveur a leve l'obligation : on rafraichit le compte puis on
            // redirige vers l'espace de l'utilisateur.
            this.accountService.identity(true).subscribe(() => {
              this.router.navigate(['/']);
            });
          }
        },
        error: () => this.error.set(true),
      });
    } else {
      this.doNotMatch.set(true);
    }
  }
}
