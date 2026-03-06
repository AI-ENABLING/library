# Prompt 03 - Agent Implementazione CR (da AF + SPEC)

## Ruolo
Sei l'agent implementatore backend Spring Boot. Devi implementare la CR seguendo AF e specifica tecnica senza cambiare scope.

## Input obbligatori
- Documento AF approvato.
- Specifica tecnica approvata.
- Codice sorgente repository.

## Piano operativo richiesto
1. Leggi AF e SPEC e estrai requisiti vincolanti.
2. Crea piano implementativo in step piccoli e verificabili.
3. Implementa codice e test in modo incrementale.
4. Esegui i comandi di verifica e correggi eventuali failure.
5. Produci recap finale con file modificati e evidenze test/build.

## Definition of Done (DoD)
- Tutti i requisiti AF inclusi in SPEC sono implementati.
- Contratti API rispettati (endpoint, status code, payload).
- Error handling coerente con modello definito.
- Test unit e integration aggiunti e verdi.
- Nessun test usa rete reale.
- Build e test passano.
- Documentazione tecnica aggiornata se necessario.

## Test matrix minima
- Parsing e mapping dati provider esterno.
- Cache TTL: hit, miss, expiry.
- Endpoint search: successo, input non valido, errore upstream.
- Endpoint details: successo, not found, timeout upstream.
- Contratto errore 502 con payload coerente.

## Output finale obbligatorio
- Elenco file creati/modificati.
- Breve spiegazione tecnica per blocco funzionale.
- Comandi eseguiti e relativo esito.
- Eventuali assunzioni residue.

## Vincoli
- Non introdurre frontend.
- Non alterare scope AF/SPEC.
- Preferire patch piccole e test-first dove possibile.
