import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, inject, signal, viewChild } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { LoginService } from 'app/login/login.service';
import { TranslateDirective } from 'app/shared/language';

@Component({
  selector: 'jhi-login',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, RouterLink, FontAwesomeModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export default class Login implements OnInit, AfterViewInit, OnDestroy {
  private static readonly COOLDOWN_PREFIX = 'douschool.loginCooldown.';

  username = viewChild<ElementRef>('username');

  readonly authenticationError = signal(false);
  readonly serverError = signal(false);
  readonly attemptsRemaining = signal<number | null>(null);
  readonly accountDeactivated = signal(false);
  readonly accountLocked = signal(false);
  readonly cooldownRemaining = signal(0);
  readonly showPassword = signal(false);

  loginForm = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    etablissementCode: new FormControl('', { nonNullable: true }),
    rememberMe: new FormControl(false, { nonNullable: true, validators: [Validators.required] }),
  });

  private readonly accountService = inject(AccountService);
  private readonly loginService = inject(LoginService);
  private readonly router = inject(Router);
  private cooldownTimer: ReturnType<typeof setInterval> | null = null;

  ngOnInit(): void {
    this.checkCooldown(this.loginForm.controls.username.value);
    this.loginForm.controls.username.valueChanges.subscribe(value => this.checkCooldown(value));

    // if already authenticated then navigate to home page
    this.accountService.identity().subscribe(() => {
      if (this.accountService.isAuthenticated()) {
        this.router.navigate(['']);
      }
    });
  }

  ngAfterViewInit(): void {
    this.username()?.nativeElement.focus();
  }

  ngOnDestroy(): void {
    this.stopCooldownTimer();
  }

  login(): void {
    if (this.cooldownRemaining() > 0) {
      return;
    }
    const username = this.loginForm.controls.username.value.trim();
    this.attemptsRemaining.set(null);
    this.accountDeactivated.set(false);
    this.accountLocked.set(false);

    this.loginService.login(this.loginForm.getRawValue()).subscribe({
      next: account => {
        this.authenticationError.set(false);
        this.serverError.set(false);
        this.attemptsRemaining.set(null);
        this.accountDeactivated.set(false);
        this.accountLocked.set(false);
        localStorage.removeItem(Login.COOLDOWN_PREFIX + username.toLowerCase());
        if (account?.mustChangePassword) {
          // Changement de mot de passe obligatoire avant tout acces.
          this.router.navigate(['/account/password']);
          return;
        }
        if (!this.router.currentNavigation()) {
          // There were no routing during login (eg from navigationToStoredUrl)
          this.router.navigate(['']);
        }
      },
      error: (error: HttpErrorResponse) => {
        // 0 = serveur injoignable, 5xx = erreur du serveur (proxy/backend arrete)
        this.serverError.set(error.status === 0 || error.status >= 500);
        if (this.serverError()) {
          this.authenticationError.set(true);
          return;
        }

        const body = error.error as { code?: string; remainingAttempts?: number; retryAfterSeconds?: number } | null;
        if (error.status === 423) {
          this.authenticationError.set(false);
          this.attemptsRemaining.set(null);
          if (body?.code === 'ACCOUNT_DISABLED') {
            this.accountDeactivated.set(true);
          } else {
            this.accountLocked.set(true);
            this.startCooldown(username, body?.retryAfterSeconds ?? 900);
          }
          return;
        }

        const remaining = body?.remainingAttempts;
        if (error.status === 401 && typeof remaining === 'number' && remaining > 0 && remaining <= 3) {
          this.authenticationError.set(false);
          this.attemptsRemaining.set(remaining);
        } else {
          this.authenticationError.set(true);
          this.attemptsRemaining.set(null);
        }
      },
    });
  }

  cooldownLabel(): string {
    const total = this.cooldownRemaining();
    const minutes = Math.floor(total / 60);
    const seconds = total % 60;
    return minutes > 0 ? `${minutes} min ${seconds.toString().padStart(2, '0')} s` : `${seconds} s`;
  }

  private startCooldown(username: string, seconds: number): void {
    if (!username) {
      return;
    }
    const key = Login.COOLDOWN_PREFIX + username.toLowerCase();
    localStorage.setItem(key, String(Date.now() + seconds * 1000));
    this.checkCooldown(username);
  }

  private checkCooldown(username: string): void {
    this.stopCooldownTimer();
    this.cooldownRemaining.set(0);
    if (!username) {
      return;
    }
    const raw = localStorage.getItem(Login.COOLDOWN_PREFIX + username.trim().toLowerCase());
    const expiresAt = raw ? Number(raw) : 0;
    if (!Number.isFinite(expiresAt) || expiresAt <= Date.now()) {
      if (raw) {
        localStorage.removeItem(Login.COOLDOWN_PREFIX + username.trim().toLowerCase());
      }
      return;
    }
    this.updateCooldown(expiresAt);
    this.cooldownTimer = setInterval(() => this.updateCooldown(expiresAt), 1000);
  }

  private updateCooldown(expiresAt: number): void {
    const remaining = Math.max(0, Math.ceil((expiresAt - Date.now()) / 1000));
    this.cooldownRemaining.set(remaining);
    if (remaining === 0) {
      this.stopCooldownTimer();
    }
  }

  private stopCooldownTimer(): void {
    if (this.cooldownTimer !== null) {
      clearInterval(this.cooldownTimer);
      this.cooldownTimer = null;
    }
  }
}
