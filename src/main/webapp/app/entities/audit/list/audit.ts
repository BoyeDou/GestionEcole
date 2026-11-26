import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TranslateModule } from '@ngx-translate/core';

import { TranslateDirective } from 'app/shared/language';

import { AuditService } from '../audit.service';
import { IAuditEvent } from '../audit.model';

@Component({
  selector: 'jhi-audit',
  templateUrl: './audit.html',
  imports: [FormsModule, TranslateModule, TranslateDirective, DatePipe],
})
export default class Audit implements OnInit {
  readonly events = signal<IAuditEvent[]>([]);
  readonly loading = signal(false);
  readonly error = signal(false);
  readonly page = signal(0);
  readonly totalElements = signal(0);
  readonly size = 25;

  login = '';
  action = '';
  entityType = '';

  private readonly auditService = inject(AuditService);

  ngOnInit(): void {
    this.load();
  }

  load(resetPage = false): void {
    if (resetPage) {
      this.page.set(0);
    }
    this.loading.set(true);
    this.error.set(false);
    this.auditService
      .search({
        page: this.page(),
        size: this.size,
        login: this.login.trim() || undefined,
        action: this.action || undefined,
        entityType: this.entityType || undefined,
      })
      .subscribe({
        next: response => {
          this.events.set(response.body ?? []);
          this.totalElements.set(Number(response.headers.get('X-Total-Count') ?? 0));
          this.loading.set(false);
        },
        error: () => {
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }

  reset(): void {
    this.login = '';
    this.action = '';
    this.entityType = '';
    this.load(true);
  }

  previous(): void {
    if (this.page() > 0) {
      this.page.update(page => page - 1);
      this.load();
    }
  }

  next(): void {
    if (this.page() + 1 < this.totalPages()) {
      this.page.update(page => page + 1);
      this.load();
    }
  }

  totalPages(): number {
    return Math.max(1, Math.ceil(this.totalElements() / this.size));
  }

  actionKey(action: string): string {
    return `audit.actions.${action}`;
  }

  entityKey(entityType?: string | null): string {
    return entityType ? `audit.entities.${entityType}` : '—';
  }

  actionClass(action: string): string {
    switch (action) {
      case 'CREATE':
        return 'bg-success';
      case 'UPDATE':
        return 'bg-primary';
      case 'DELETE':
      case 'CANCEL':
        return 'bg-danger';
      case 'ARCHIVE':
        return 'bg-secondary';
      case 'RESTORE':
        return 'bg-info';
      case 'QR_VERIFICATION':
        return 'bg-warning';
      default:
        return 'bg-dark';
    }
  }
}
