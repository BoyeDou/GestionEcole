import { TestBed } from '@angular/core/testing';

import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { AuthServerProvider } from 'app/core/auth/auth-jwt.service';
import { ApplicationConfigService } from 'app/core/config/application-config.service';

import { MessagerieRealtimeService } from './messagerie-realtime.service';

describe('MessagerieRealtimeService', () => {
  let service: MessagerieRealtimeService;
  let fetchMock: ReturnType<typeof vi.fn>;
  const encoder = new TextEncoder();

  interface FluxReader {
    read: () => Promise<{ value?: Uint8Array; done: boolean }>;
    cancel: () => Promise<void>;
  }

  function flux(chunks: string[]): FluxReader {
    let index = 0;
    return {
      read: () =>
        Promise.resolve(index < chunks.length ? { value: encoder.encode(chunks[index++]), done: false } : { value: undefined, done: true }),
      cancel: () => Promise.resolve(),
    };
  }

  beforeEach(() => {
    fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);
    TestBed.configureTestingModule({
      providers: [
        MessagerieRealtimeService,
        { provide: ApplicationConfigService, useValue: { getEndpointFor: () => '/api/messages' } },
        { provide: AuthServerProvider, useValue: { getToken: () => 'jeton' } },
      ],
    });
    service = TestBed.inject(MessagerieRealtimeService);
  });

  afterEach(() => {
    service.stop();
    vi.unstubAllGlobals();
  });

  it('devrait diffuser les evenements recus', async () => {
    fetchMock.mockResolvedValue({
      ok: true,
      body: {
        getReader: () =>
          flux(['event: connected\ndata: {"login":"admin"}\n\n', 'event: MESSAGE\ndata: {"conversationId":4,"message":{"id":7}}\n\n']),
      },
    });
    const recus: unknown[] = [];
    service.events$.subscribe(event => recus.push(event));

    service.start();

    await vi.waitFor(() => expect(recus).toHaveLength(1));
    expect(recus[0]).toEqual({ type: 'MESSAGE', payload: { conversationId: 4, message: { id: 7 } } });
  });

  it('devrait authentifier le flux avec le jeton bearer', async () => {
    fetchMock.mockResolvedValue({ ok: true, body: { getReader: () => flux([]) } });

    service.start();

    await vi.waitFor(() => expect(fetchMock).toHaveBeenCalled());
    const [url, options] = fetchMock.mock.calls[0];
    expect(url).toBe('/api/messages/stream');
    expect(options.headers.Authorization).toBe('Bearer jeton');
    expect(options.headers.Accept).toBe('text/event-stream');
  });
});
