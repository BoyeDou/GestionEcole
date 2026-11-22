import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { SearchResponse } from './search.model';

@Injectable({ providedIn: 'root' })
export class SearchService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/search');

  search(q: string): Observable<SearchResponse> {
    return this.http.get<SearchResponse>(this.resourceUrl, { params: { q } });
  }
}
