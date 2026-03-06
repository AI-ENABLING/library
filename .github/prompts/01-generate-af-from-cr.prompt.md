# Prompt 01 - Genera AF da Change Request

## Obiettivo
Genera una Analisi Funzionale (AF) completa e chiara partendo da una Change Request (CR) backend.

## Input richiesto
- Testo CR (user story, requisiti, vincoli).
- Contesto sistema esistente (stack, endpoint attuali, limiti architetturali).

## Istruzioni operative
1. Interpreta la CR dal punto di vista business e utente.
2. Se il contesto e ambiguo, esplicita assunzioni minime e conservative.
3. Definisci scope e out-of-scope in modo netto.
4. Traduce i requisiti in comportamenti osservabili lato API.
5. Definisci criteri di accettazione testabili (Given/When/Then o equivalenti).
6. Mantieni lingua italiana tecnica e stile sintetico.

## Formato output obbligatorio
- `Titolo`
- `Contesto`
- `Obiettivi`
- `Stakeholder`
- `User story`
- `Requisiti funzionali (RF#)`
- `Requisiti non funzionali (RNF#)`
- `Scope / Out of scope`
- `Contratti API ad alto livello`
- `Gestione errori attesa`
- `Criteri di accettazione`
- `Rischi e dipendenze`
- `Decisioni aperte (solo se inevitabili)`

## Vincoli
- Nessuna soluzione UI/frontend.
- Nessun dettaglio implementativo basso livello (quello appartiene alla specifica tecnica).
- Ogni requisito deve essere verificabile.
