import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { INote, NewNote } from '../note.model';

export type PartialUpdateNote = Partial<INote> & Pick<INote, 'id'>;

type RestOf<T extends INote | NewNote> = Omit<T, 'datenote'> & {
  datenote?: string | null;
};

export type RestNote = RestOf<INote>;

export type NewRestNote = RestOf<NewNote>;

export type PartialUpdateRestNote = RestOf<PartialUpdateNote>;

@Injectable()
export class NotesService {
  readonly notesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly notesResource = httpResource<RestNote[]>(() => {
    const params = this.notesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of note that have been fetched. It is updated when the notesResource emits a new value.
   * In case of error while fetching the notes, the signal is set to an empty array.
   */
  readonly notes = computed(() =>
    (this.notesResource.hasValue() ? this.notesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/notes');

  protected convertValueFromServer(restNote: RestNote): INote {
    return {
      ...restNote,
      datenote: restNote.datenote ? dayjs(restNote.datenote) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class NoteService extends NotesService {
  protected readonly http = inject(HttpClient);

  create(note: NewNote): Observable<INote> {
    const copy = this.convertValueFromClient(note);
    return this.http.post<RestNote>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(note: INote): Observable<INote> {
    const copy = this.convertValueFromClient(note);
    return this.http
      .put<RestNote>(`${this.resourceUrl}/${encodeURIComponent(this.getNoteIdentifier(note))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(note: PartialUpdateNote): Observable<INote> {
    const copy = this.convertValueFromClient(note);
    return this.http
      .patch<RestNote>(`${this.resourceUrl}/${encodeURIComponent(this.getNoteIdentifier(note))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<INote> {
    return this.http.get<RestNote>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<INote[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestNote[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getNoteIdentifier(note: Pick<INote, 'id'>): number {
    return note.id;
  }

  compareNote(o1: Pick<INote, 'id'> | null, o2: Pick<INote, 'id'> | null): boolean {
    return o1 && o2 ? this.getNoteIdentifier(o1) === this.getNoteIdentifier(o2) : o1 === o2;
  }

  addNoteToCollectionIfMissing<Type extends Pick<INote, 'id'>>(
    noteCollection: Type[],
    ...notesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const notes: Type[] = notesToCheck.filter(isPresent);
    if (notes.length > 0) {
      const noteCollectionIdentifiers = noteCollection.map(noteItem => this.getNoteIdentifier(noteItem));
      const notesToAdd = notes.filter(noteItem => {
        const noteIdentifier = this.getNoteIdentifier(noteItem);
        if (noteCollectionIdentifiers.includes(noteIdentifier)) {
          return false;
        }
        noteCollectionIdentifiers.push(noteIdentifier);
        return true;
      });
      return [...notesToAdd, ...noteCollection];
    }
    return noteCollection;
  }

  protected convertValueFromClient<T extends INote | NewNote | PartialUpdateNote>(note: T): RestOf<T> {
    return {
      ...note,
      datenote: note.datenote?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestNote): INote {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestNote[]): INote[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
