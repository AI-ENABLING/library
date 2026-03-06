# Prompt 02 - Genera Specifica Tecnica da AF

## Obiettivo
Produrre una specifica tecnica decision-complete per implementare una CR backend Spring Boot a partire dall'AF.

## Input richiesto
- AF approvata.
- Vincoli tecnologici e architetturali del repository.
- Eventuali standard team (error model, naming, test, logging).

## Istruzioni operative
1. Deriva componenti tecnici direttamente dai requisiti AF, senza cambiare scope.
2. Definisci contratti API completi (query/path params, status code, payload).
3. Progetta data model/DTO, mapping, servizi e client esterni.
4. Definisci strategia cache TTL, timeout e resilienza.
5. Definisci error handling coerente con payload standard.
6. Definisci piano test unit + integration con mock upstream.
7. Elimina decisioni residue: chi implementa non deve scegliere nulla di critico.

## Formato output obbligatorio
- `Titolo`
- `Baseline tecnica`
- `Architettura target`
- `API contract dettagliato`
- `Modelli dati e mapping`
- `Componenti applicativi (controller/service/client/cache)`
- `Resilienza e gestione errori`
- `Strategia test (unit/integration)`
- `Definition of Done`
- `Piano implementativo incrementale`

## Vincoli
- Solo backend Spring Boot.
- No dipendenze da rete reale nei test.
- Se AF e incompleta, segnala assunzioni esplicite e minimali.
