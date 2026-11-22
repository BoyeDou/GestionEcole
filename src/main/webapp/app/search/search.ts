import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { TranslateDirective } from 'app/shared/language';

import { SearchItem } from './search.model';
import { SearchService } from './search.service';

@Component({
  selector: 'jhi-search',
  templateUrl: './search.html',
  styleUrl: './search.scss',
  imports: [RouterLink, FormsModule, FontAwesomeModule, TranslateModule, TranslateDirective],
})
export default class Search implements OnInit {
  readonly resultats = signal<SearchItem[]>([]);
  readonly isLoading = signal(false);
  readonly error = signal(false);
  readonly terme = signal('');
  readonly searched = signal(false);

  private readonly searchService = inject(SearchService);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);

  ngOnInit(): void {
    this.activatedRoute.queryParamMap.subscribe(params => {
      const q = params.get('q') ?? '';
      this.terme.set(q);
      if (q.trim().length >= 2) {
        this.load(q.trim());
      } else {
        this.resultats.set([]);
        this.searched.set(false);
      }
    });
  }

  load(q: string): void {
    this.isLoading.set(true);
    this.error.set(false);
    this.searchService.search(q).subscribe({
      next: response => {
        this.resultats.set(response.resultats);
        this.isLoading.set(false);
        this.searched.set(true);
      },
      error: () => {
        this.error.set(true);
        this.isLoading.set(false);
        this.searched.set(true);
      },
    });
  }

  submit(): void {
    const q = this.terme().trim();
    if (q.length < 2) {
      return;
    }
    this.router.navigate(['/recherche'], { queryParams: { q } });
  }

  typeLabel(type: string): string {
    switch (type) {
      case 'ELEVE':
        return 'Élève';
      case 'PARENT':
        return 'Parent';
      case 'CLASSE':
        return 'Classe';
      case 'ENSEIGNANT':
        return 'Enseignant';
      default:
        return type;
    }
  }

  typeClass(type: string): string {
    switch (type) {
      case 'ELEVE':
        return 'bg-primary';
      case 'PARENT':
        return 'bg-info';
      case 'CLASSE':
        return 'bg-success';
      case 'ENSEIGNANT':
        return 'bg-warning text-dark';
      default:
        return 'bg-secondary';
    }
  }
}
