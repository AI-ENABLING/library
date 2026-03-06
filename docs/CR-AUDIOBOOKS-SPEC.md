# Specifica Tecnica - CR Audiobooks LibriVox

## 1. Baseline tecnica
- Stack attuale: Spring Boot 3.4.5, Java 17, Spring Web, Spring Data JPA, H2.
- Modulo applicativo: monolite backend con package root `it.accenture.library`.
- Endpoint esistenti (`/books`, `/user`, `/loan`) non devono essere alterati.
- Questa CR aggiunge nuovi endpoint read-only per audiobooks senza persistenza DB.

## 2. Architettura target
Nuovo flusso backend:
1. `AudiobookController` riceve richiesta.
2. `AudiobookService` valida input e coordina cache/client/mapping.
3. `InMemoryTtlCache` verifica hit/miss/expiry.
4. `LibriVoxClient` invoca API esterna con timeout.
5. `AudiobookMapper` converte payload esterno in DTO API interna.
6. In caso errore upstream, eccezione tradotta in risposta `502`.

## 3. Public API contract

### 3.1 GET /audiobooks/search
#### Query params
- `title` (required, non blank, min 2 char dopo trim)
- `limit` (optional, integer, default `10`, range `1..50`)

#### Response 200
```json
[
  {
    "id": "123",
    "title": "The Adventures of Sherlock Holmes",
    "authors": ["Arthur Conan Doyle"],
    "language": "English",
    "totalTimeSeconds": 38400
  }
]
```

#### Error responses
- `400 Bad Request`: parametro non valido
- `502 Bad Gateway`: errore upstream

### 3.2 GET /audiobooks/{id}
#### Path params
- `id` (required, numeric string)

#### Response 200
```json
{
  "id": "123",
  "title": "The Adventures of Sherlock Holmes",
  "authors": ["Arthur Conan Doyle"],
  "language": "English",
  "description": "Public domain audiobook",
  "totalTimeSeconds": 38400,
  "tracks": [
    {
      "id": "t1",
      "title": "A Scandal in Bohemia",
      "durationSeconds": 2100,
      "url": "https://example.org/track.mp3"
    }
  ]
}
```

#### Error responses
- `404 Not Found`: id assente su provider
- `400 Bad Request`: id non valido
- `502 Bad Gateway`: errore upstream

### 3.3 Standard payload errore upstream
```json
{
  "error": {
    "code": "UPSTREAM_UNAVAILABLE",
    "message": "Unable to fetch data from LibriVox",
    "traceId": "optional-correlation-id"
  }
}
```

## 4. Modelli dati e mapping

### 4.1 DTO pubblici
- `AudiobookSummaryResponse`
  - `id: String`
  - `title: String`
  - `authors: List<String>`
  - `language: String`
  - `totalTimeSeconds: Integer` (nullable)
- `AudiobookResponse`
  - `id: String`
  - `title: String`
  - `authors: List<String>`
  - `language: String`
  - `description: String` (nullable)
  - `totalTimeSeconds: int`
  - `tracks: List<AudiobookTrackResponse>`
- `AudiobookTrackResponse`
  - `id: String`
  - `title: String`
  - `durationSeconds: int`
  - `url: String`

### 4.2 Client DTO provider (interni)
- `LibriVoxAudiobookItem`
- `LibriVoxTrackItem`
- `LibriVoxAuthorItem`

I DTO provider restano interni al package integration e non esposti fuori.

### 4.3 Regole mapping
- `authors[]`: da campi autore provider; fallback lista vuota.
- `language`: fallback `"unknown"` se non presente.
- `durationSeconds`: da parser durate (`HH:MM:SS` o `MM:SS`), fallback `0`.
- `totalTimeSeconds`:
  - se tracce disponibili: somma `durationSeconds`.
  - altrimenti usa valore audiobook provider se mappabile.
  - se non disponibile: `0`.

## 5. Componenti applicativi da introdurre

### 5.1 Controller
- `it.accenture.library.controller.AudiobookController`
  - `GET /audiobooks/search`
  - `GET /audiobooks/{id}`

### 5.2 Service
- `it.accenture.library.service.AudiobookService`
  - `searchByTitle(String title, int limit)`
  - `getDetails(String id)`

### 5.3 Integration client
- `it.accenture.library.integration.librivox.LibriVoxClient`
  - `searchAudiobooks(String title, int limit)`
  - `getAudiobookById(String id)`
  - `getTracksByProjectId(String id)`
- Endpoint provider:
  - `https://librivox.org/api/feed/audiobooks?format=json&extended=1`
  - `https://librivox.org/api/feed/audiotracks?format=json`

### 5.4 Cache
- `it.accenture.library.cache.InMemoryTtlCache<K,V>`
  - API minima: `get`, `put`, `evictExpired`, `clear`
  - TTL fisso: `300s`
- Chiavi:
  - Search: `search::<normalizedTitle>::<limit>`
  - Details: `details::<id>`

### 5.5 Mapper e utility
- `it.accenture.library.mapper.AudiobookMapper`
- `it.accenture.library.util.DurationParser`
  - supporta `HH:MM:SS` e `MM:SS`
  - input invalido -> `0`

## 6. Resilienza e gestione errori

### 6.1 Timeout
- Connessione e read timeout configurabili via properties:
  - `librivox.client.connect-timeout-ms` (default `2000`)
  - `librivox.client.read-timeout-ms` (default `8000`)

### 6.2 Eccezioni
- `UpstreamServiceException` per timeout/5xx/parse failure provider.
- `ResourceNotFoundException` per dettaglio id inesistente.
- `InvalidRequestException` per input invalidi.

### 6.3 Error mapping HTTP
- `@RestControllerAdvice` centralizzato:
  - `InvalidRequestException` -> `400`
  - `ResourceNotFoundException` -> `404`
  - `UpstreamServiceException` -> `502`

## 7. Strategia test

### 7.1 Unit tests
- `DurationParserTest`
  - parse validi (`00:10:05`, `10:05`, `0:59`)
  - input invalidi (`""`, `abc`, `1:2:3:4`) -> `0`
- `AudiobookMapperTest`
  - mapping autori/lingua/descrizione
  - calcolo `totalTimeSeconds` da tracce
- `InMemoryTtlCacheTest`
  - hit entro TTL
  - expiry dopo TTL (mock clock/fake time)
  - chiavi isolate search vs details

### 7.2 Integration tests (Spring)
- `AudiobookControllerIT` con `MockMvc` o `WebMvcTest`.
- Mock `LibriVoxClient` o `MockRestServiceServer` (no rete reale).
- Casi minimi:
  - search success `200`
  - details success `200`
  - validation failure `400`
  - details not found `404`
  - upstream timeout/failure `502` + payload coerente

## 8. Definition of Done
- Endpoint `/audiobooks/search` e `/audiobooks/{id}` implementati e documentati.
- Cache TTL attiva su search/details.
- Timeout e mapping errori upstream a `502` funzionanti.
- Test unit e integration verdi e non flaky.
- Nessuna regressione su endpoint esistenti.
- Build Maven verde.

## 9. Piano implementativo incrementale
1. Introdurre DTO API + eccezioni + error handler standard.
2. Implementare client LibriVox e DTO provider.
3. Implementare parser durata e mapper audiobook/tracks.
4. Implementare cache TTL in-memory.
5. Implementare service orchestration.
6. Esporre controller REST e validazioni input.
7. Aggiungere test unit e integration con mock.
8. Eseguire `mvn test` e fix failure fino a verde.
