import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { AbsenceInfo, MonEspace, NoteInfo, NoteRequest } from './mon-espace.model';

@Injectable({ providedIn: 'root' })
export class MonEspaceService {
  private readonly http = inject(HttpClient);
  private readonly applicationConfigService = inject(ApplicationConfigService);
  private readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/mon-espace');

  load(): Observable<MonEspace> {
    return this.http.get<MonEspace>(this.resourceUrl);
  }

  createNote(note: NoteRequest): Observable<NoteInfo> {
    return this.http.post<NoteInfo>(`${this.resourceUrl}/notes`, note);
  }

  saveNotes(notes: NoteRequest[]): Observable<NoteInfo[]> {
    return this.http.post<NoteInfo[]>(`${this.resourceUrl}/notes/bulk`, notes);
  }

  createAbsence(absence: {
    eleveId: number;
    dateabsence?: string | null;
    motif?: string | null;
    nbrheures?: number | null;
  }): Observable<AbsenceInfo> {
    return this.http.post<AbsenceInfo>(`${this.resourceUrl}/absences`, absence);
  }

  deleteAbsence(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/absences/${id}`);
  }

  justifierAbsence(id: number, motif: string): Observable<AbsenceInfo> {
    return this.http.put<AbsenceInfo>(`${this.resourceUrl}/absences/${id}/justifier`, { motif });
  }
}
