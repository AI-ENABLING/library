# AF - Change Request Audiobooks LibriVox

## Contesto
Il backend `library` espone API REST per libri, utenti e prestiti. Per il workshop serve una estensione backend-only che permetta a un utente pubblico di esplorare un catalogo audiolibri senza autenticazione, usando dati LibriVox.

## Obiettivi
- Introdurre due endpoint pubblici per ricerca e dettaglio audiolibri.
- Restituire metadati e tracce con durate normalizzate in secondi.
- Garantire comportamento stabile con timeout, cache TTL e gestione errori coerente.

## Stakeholder
- Utente API consumer (frontend, script, integrazioni esterne).
- Team backend Spring Boot.
- Team workshop/training che usera AF e specifica come input per agent implementatore.

## User Story
Come utente voglio cercare audiolibri pubblici e ottenere metadati + tracce, cosi da poter esplorare un catalogo senza registrazione.

## Scope
### In scope
- `GET /audiobooks/search?title=...&limit=...`
- `GET /audiobooks/{id}`
- Integrazione API LibriVox (`audiobooks`, `audiotracks`)
- Mapping durata in secondi e calcolo `totalTimeSeconds`
- Cache in-memory TTL 5 minuti
- Timeout chiamate upstream e risposta `502` coerente in caso di errore provider
- Test unit e integration senza rete reale

### Out of scope
- UI o componenti frontend
- Autenticazione/autorizzazione
- Persistenza su database per il catalogo audiobooks
- Retry complessi/circuit breaker avanzati
- Modifiche a endpoint esistenti (`/books`, `/user`, `/loan`)

## Requisiti Funzionali
- RF1: Il sistema deve cercare audiolibri per titolo su LibriVox e restituire una lista sintetica.
- RF2: Il sistema deve restituire il dettaglio di un audiolibro, incluse tracce, lingua, autori e descrizione quando disponibile.
- RF3: Il sistema deve convertire durate testuali in secondi e calcolare `totalTimeSeconds` dalla somma tracce quando disponibili.
- RF4: Il sistema deve usare cache in-memory con TTL 300 secondi su ricerca e dettaglio.
- RF5: Il sistema deve gestire timeout/errori upstream restituendo `502 Bad Gateway` con payload errore coerente.
- RF6: Il sistema deve validare input minimi (`title` obbligatorio per search, `limit` range valido, `id` valido per dettaglio).

## Requisiti Non Funzionali
- RNF1: Timeout chiamate HTTP verso LibriVox configurato (default target 8 secondi).
- RNF2: Nessun test deve dipendere da rete reale.
- RNF3: Comportamento deterministico su cache TTL (hit/miss/expiry).
- RNF4: Contratto errore uniforme per integrazione upstream.

## Contratti API ad alto livello
### GET /audiobooks/search
- Query params:
  - `title` (obbligatorio)
  - `limit` (opzionale, default 10, massimo definito in specifica tecnica)
- `200 OK`: lista di audiobook summary
- `400 Bad Request`: input non valido
- `502 Bad Gateway`: errore upstream LibriVox

### GET /audiobooks/{id}
- Path param:
  - `id` (obbligatorio)
- `200 OK`: dettaglio audiobook con tracce
- `404 Not Found`: audiobook non trovato
- `502 Bad Gateway`: errore upstream LibriVox

## Modello errore atteso
In caso di failure upstream (timeout, 5xx, payload non mappabile):

```json
{
  "error": {
    "code": "UPSTREAM_UNAVAILABLE",
    "message": "Unable to fetch data from LibriVox",
    "traceId": "optional-correlation-id"
  }
}
```

`traceId` e opzionale ma raccomandato se presente nel contesto richiesta.

## Criteri di Accettazione
- CA1: Chiamando `/audiobooks/search?title=sherlock&limit=2` il sistema restituisce massimo 2 risultati mappati secondo contratto.
- CA2: Chiamando `/audiobooks/{id}` con id valido il sistema restituisce tracce e `totalTimeSeconds > 0` se tracce con durata sono disponibili.
- CA3: Due chiamate identiche entro TTL usano cache (nessuna nuova chiamata upstream osservabile nei test).
- CA4: Scaduto TTL, la chiamata successiva rigenera dati da upstream.
- CA5: In caso timeout upstream, endpoint risponde `502` con payload errore coerente.
- CA6: Tutti i test unit/integration definiti in specifica risultano verdi.

## Dipendenze e Rischi
- Dipendenza esterna: disponibilita e formato payload API LibriVox.
- Rischio: campi durata non uniformi.
  - Mitigazione: parser robusto e fallback a 0 quando non parsabile.
- Rischio: latenza provider.
  - Mitigazione: timeout + cache TTL.
