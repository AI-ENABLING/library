# Sequence Mockup - CR Audiobooks LibriVox

## Scenario A - Ricerca audiobooks (`GET /audiobooks/search`)

```mermaid
sequenceDiagram
    autonumber
    participant C as API Client
    participant CTRL as AudiobookController
    participant SVC as AudiobookService
    participant CACHE as InMemoryTtlCache
    participant LV as LibriVoxClient
    participant EXT as LibriVox API

    C->>CTRL: GET /audiobooks/search?title=sherlock&limit=10
    CTRL->>SVC: searchByTitle(title, limit)
    SVC->>CACHE: get(search::sherlock::10)
    alt Cache hit and not expired
        CACHE-->>SVC: cached summaries
        SVC-->>CTRL: summaries
        CTRL-->>C: 200 OK + summaries
    else Cache miss or expired
        SVC->>LV: searchAudiobooks(title, limit)
        LV->>EXT: GET /api/feed/audiobooks?format=json&extended=1...
        EXT-->>LV: provider payload
        LV-->>SVC: raw items
        SVC->>SVC: map provider -> summary DTO
        SVC->>CACHE: put(search::sherlock::10, summaries, ttl=300s)
        SVC-->>CTRL: summaries
        CTRL-->>C: 200 OK + summaries
    end
```

## Scenario B - Dettaglio audiobook (`GET /audiobooks/{id}`)

```mermaid
sequenceDiagram
    autonumber
    participant C as API Client
    participant CTRL as AudiobookController
    participant SVC as AudiobookService
    participant CACHE as InMemoryTtlCache
    participant LV as LibriVoxClient
    participant EXT as LibriVox API

    C->>CTRL: GET /audiobooks/123
    CTRL->>SVC: getDetails("123")
    SVC->>CACHE: get(details::123)
    alt Cache hit and not expired
        CACHE-->>SVC: cached detail
        SVC-->>CTRL: detail DTO
        CTRL-->>C: 200 OK + detail
    else Cache miss or expired
        SVC->>LV: getAudiobookById(123)
        LV->>EXT: GET /api/feed/audiobooks?id=123&format=json&extended=1
        EXT-->>LV: audiobook payload
        SVC->>LV: getTracksByProjectId(123)
        LV->>EXT: GET /api/feed/audiotracks?project_id=123&format=json
        EXT-->>LV: tracks payload
        LV-->>SVC: audiobook + tracks
        SVC->>SVC: parse durations + compute totalTimeSeconds
        SVC->>CACHE: put(details::123, detail, ttl=300s)
        SVC-->>CTRL: detail DTO
        CTRL-->>C: 200 OK + detail
    end

    opt Upstream timeout or provider error
        LV-->>SVC: UpstreamServiceException
        SVC-->>CTRL: propagate exception
        CTRL-->>C: 502 Bad Gateway + error payload
    end
```
