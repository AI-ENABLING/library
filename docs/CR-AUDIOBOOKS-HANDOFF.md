# Handoff Operativo - Agent Implementazione CR Audiobooks

## Input da fornire al terzo agent
- `docs/CR-AUDIOBOOKS-AF.md`
- `docs/CR-AUDIOBOOKS-SPEC.md`
- `docs/CR-AUDIOBOOKS-SEQUENCE.md`
- `.github/prompts/03-implement-cr-from-af-spec.prompt.md`

## Obiettivo implementazione
Implementare la CR Audiobooks LibriVox nel backend Spring Boot con endpoint search/details, cache TTL, timeout upstream, mapping durate in secondi, gestione errori 502 e test completi.

## Definition of Done
- Endpoint `GET /audiobooks/search` e `GET /audiobooks/{id}` implementati.
- Contratti request/response coerenti con SPEC.
- Error model upstream coerente (`UPSTREAM_UNAVAILABLE`, `message`, `traceId` opzionale).
- Cache TTL 300 secondi funzionante.
- Timeout client upstream configurabile e rispettato.
- Test unit + integration aggiunti, verdi, non flaky.
- Nessuna rete reale nei test.
- Build Maven verde.

## Test matrix minima obbligatoria
- Parser durata: formati validi e invalidi.
- Mapper audiobook/tracks: campi mancanti, autori multipli, lingua assente.
- Cache TTL: hit/miss/expiry.
- API search: 200, 400, 502.
- API details: 200, 404, 400, 502.

## Output atteso dal terzo agent
- Piano implementativo sintetico.
- Patch con elenco file creati/modificati.
- Comandi eseguiti (`mvn test`, eventuale build) con esito.
- Recap tecnico breve con rischi residui.
