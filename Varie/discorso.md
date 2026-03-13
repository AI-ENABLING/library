# Discorso — GitHub Copilot: Dallo Sviluppo Assistito allo Sviluppo Agentico

---

## 1. Introduzione (Slide 1) — ⏱ 4 min

**Apertura:** "Buongiorno a tutti, grazie di essere qui."

**Punti chiave:**
- Copilot NON è solo autocomplete → è un cambio di paradigma
- Complessità esplosa: stack articolati, microservizi, CI/CD, aspettative su qualità/sicurezza/velocità
- Sottotitolo: **"Dallo sviluppo assistito allo sviluppo agentico"**
  - da *"mi aiuti mentre scrivo"* → a *"ti delego una parte del lavoro"*
- Progetto demo reale: **library management** — Spring Boot 3.4.5, Java 17
  - 3 domini: libri, utenti, prestiti
  - 3 controller: `BookController`, `UserController`, `LoanController`
  - AI: `BookDescriptionService` (LangChain4j)
  - Cache: `InMemoryTtlCache` con TTL
  - DB: H2 in-memory, seed da `data.sql`

**✅ Check:**
- [ ] Cambio di paradigma, non solo autocomplete
- [ ] Sottotitolo: assistito → agentico
- [ ] Progetto demo presentato con nomi classi

---

## 2. Agenda (Slide 2) — ⏱ 2 min

**Punti chiave:**
- Percorso progressivo: dal semplice al complesso
- Cosa vedremo:
  1. Cos'è Copilot
  2. Modalità di utilizzo (Ask / Plan / Agent)
  3. Avvio e inizializzazione del progetto
  4. Struttura e governance delle istruzioni
  5. Automazione dei test
  6. Documentazione
  7. Skills, Agent avanzati e MCP
- "Non comandi a memoria, ma come cambia il modo di lavorare"

**✅ Check:**
- [ ] Tutti e 7 i punti dell'agenda della slide citati

---

## 3. Cos'è GitHub Copilot (Slide 3) — ⏱ 6 min

**Punti chiave:**
- Vive **dentro l'IDE** — non è un tool esterno
- 3 fonti di contesto:
  - codice che stai scrivendo ora
  - codice già nel progetto — entity `Book`, `User`, `Loan`, configurazioni `application.properties`
  - commenti in linguaggio naturale
- Da **pair programming** (io + sviluppatore) a **peer programming** (io + collega artificiale)
- 4 capacità: genera codice, propone test, suggerisce refactor, aiuta documentazione
- **Il developer resta il decision maker** — Copilot propone, noi decidiamo
- Arco evoluzione nella slide: AI → Gen AI → Copilots → **Agents** → ?
  - "Oggi vi porto fino agli Agents"

**✅ Check:**
- [ ] Dentro l'IDE
- [ ] 3 fonti contesto (citare entity `Book`, `User`, `Loan`)
- [ ] Pair → peer programming
- [ ] 4 capacità
- [ ] Decision maker
- [ ] Arco: AI → Gen AI → Copilots → Agents → ?

---

## 4. Modalità di utilizzo: Ask, Plan, Agent (Slide 4) — ⏱ 8 min

### 4a. Modalità Ask
- È una **chat** — fai domande, ottieni risposte
- **Non modifica file** — perfetta per imparare e esplorare
- **Esempio progetto:** apri `InMemoryTtlCache` (`it.accenture.library.cache`)
  - costruttore: `InMemoryTtlCache(long ttlSeconds, Clock clock)`
  - domanda: *"Perché accetta un Clock?"*
  - risposta: il metodo `isExpired` usa `Instant.now(clock)` → nei test passi `Clock.fixed()`
  - ha letto il record `CacheEntry` con campi `value` e `insertedAt`

### 4b. Modalità Plan
- Non scrive codice: **ragiona** e produce piano strutturato
- **Esempio progetto:** CR Audiobooks con API LibriVox
  - user story: "cercare audiolibri pubblici senza registrazione"
  - 2 endpoint: `GET /audiobooks/search?title=...&limit=...` e `GET /audiobooks/{id}`
  - Copilot ha analizzato il pattern `BookController` → `BookFacade` → `BookService` e ha proposto:
    - `AudiobookController` come `BookController`
    - `AudiobookFacade` come `BookFacade`
    - `AudiobookService` con client HTTP verso LibriVox
    - Cache: `InMemoryTtlCache` a TTL 5 min
    - Errori: `BibliotecaException` → 502
- "Prima di fare, pensiamo"

### 4c. Modalità Agent
- Il vero salto: l'Agent **esegue**
  - Modifica più file
  - Esegue comandi terminale (`./mvnw clean test`)
  - **Self-healing**: se test fallisce, si auto-corregge
  - Genera Pull Request
- **Esempio progetto:** *"Implementa feature Audiobooks da docs/CR-AUDIOBOOKS-SPEC.md"*
  - crea `AudiobookController`, `AudiobookFacade`, `AudiobookService`, `LibriVoxClient`
  - DTO: `AudiobookRTO` (come `BookRTO` con costruttore da entity), `AudiobookTO` (come `BookTO`)
  - tutto seguendo `.github/copilot-instructions.md`
- **Scala:** chiedere → pianificare → **delegare**

**✅ Check:**
- [ ] Ask: chat, non modifica file, esempio `InMemoryTtlCache` + `Clock` + `isExpired` + `CacheEntry`
- [ ] Plan: ragiona, piano strutturato, esempio CR Audiobooks, pattern replicato da Book*
- [ ] Agent: esegue, multi-file, `./mvnw clean test`, self-healing, PR
- [ ] Esempio classi generate con convenzione DTO (`BookRTO(Book)`, `BookTO`)
- [ ] Scala: chiedere → pianificare → delegare

---

## 5. Avvio e Governance del Progetto (Slide 5 + 6) — ⏱ 8 min

### 5a. Il comando /init
- In VS Code, scrivi `/init` nella chat
- Copilot **analizza il progetto**: directory, naming, dipendenze `pom.xml`, `application.properties`
- Genera `copilot-instructions.md` — **sempre attivo**
- **Nel nostro progetto ha capito:**
  - layer: `BookController` → `BookFacade` → `BookService` → `BookRepository`
  - mapping nei costruttori: `new BookRTO(book)` / `new Book(bookTO)`
  - log in italiano: `log.info("findBookById chiamato con id={}", id)` in `BookService`
  - test: JUnit 5 + Mockito + AssertJ
  - AI: `BookDescriptionService` — interfaccia `@AiService` con `@SystemMessage("Sei un assistente bibliotecario")` + `@UserMessage`
  - eccezioni: `BibliotecaException` con campo `customMessage`
- Da quel momento: **ogni suggerimento è coerente** col team — basta codice generico

### 5b. Cartella .github = centro di comando
- **`copilot-instructions.md`** — istruzioni repository-wide
  - tech stack (Java 17, Spring Boot 3.4.5, LangChain4j 0.36.0, H2)
  - architettura, naming (suffissi `Controller`, `Service`, `Facade`, `RTO`, `TO`)
  - errori (`BibliotecaException`, 502 upstream), delivery checklist
- **`.github/instructions/`** — istruzioni path-scoped
  - `test-conventions.instructions.md` con `applyTo: src/test/**`
  - naming test: `should_returnBookRTO_when_bookExists`
  - AssertJ (`assertThat(...)` non `assertEquals`)
  - `@Mock` + `@InjectMocks`, dati deterministici (`validBookTO`, `expiredCacheEntry`)
  - Copilot le legge **solo lavorando sui test**
- **`.github/agents/`** — agenti custom
  - `reviewer.agent.md` — read-only, `tools: [read, search]`
  - checklist: layer, logica fuori controller, `BibliotecaException`, mapping constructor-based
- **`.github/skills/`** — workflow riutilizzabili (dettagli in sez. 9)
- **Concetto:** più regole = più risultati prevedibili

**✅ Check:**
- [ ] `/init`: analisi progetto → genera istruzioni always-on
- [ ] Layer: `BookController` → `BookFacade` → `BookService` → `BookRepository`
- [ ] Mapping: `new BookRTO(book)`, `new Book(bookTO)`
- [ ] Log: `log.info(...)` in `BookService`, in italiano
- [ ] AI: `BookDescriptionService`, `@AiService`, `@SystemMessage`, `@UserMessage`
- [ ] `BibliotecaException` con `customMessage`
- [ ] 4 livelli `.github/`: instructions, instructions/path-scoped, agents/, skills/
- [ ] `test-conventions.instructions.md` — `applyTo: src/test/**`, naming, AssertJ
- [ ] `reviewer.agent.md` — read-only, checklist
- [ ] Più regole = più prevedibile

---

## 6. Automazione dei Test (Slide 7) — ⏱ 5 min

**Apertura:** "Quanti di voi hanno mai detto 'I test li scrivo dopo'?" → dopo = mai

### Con Ask
- Seleziona `BookFacade` (`it.accenture.library.facade`, inietta `BookService` via `@RequiredArgsConstructor`)
- Chiedi: *"Genera test unitari mockando BookService"*
- Genera `BookFacadeTest`:
  - `@Mock BookService bookService` + `@InjectMocks BookFacade bookFacade`
  - naming: `should_returnBookRTO_when_bookExists()`
  - `when(bookService.findBookById(1L)).thenReturn(expectedRTO)`
  - AssertJ: `assertThat(result).extracting(BookRTO::getTitle).isEqualTo("Il Nome della Rosa")` — dal seed `data.sql`!
  - scenari: trovato, non trovato (`null`), lista

### Con Agent
- Genera intera suite per `BookService` (ha try-catch AI + fallback `"[Descrizione AI non disponibile]"`)
- Esegue `./mvnw clean test`
- **Self-healing** fino a verde
- **Esempio cache:** test di `InMemoryTtlCache`
  - `Clock.fixed(Instant.parse("2024-01-01T00:00:00Z"), ZoneOffset.UTC)`
  - `cache.put("key", "value")` → avanza clock oltre TTL → `cache.get("key")` = `Optional.empty()`
  - niente `Thread.sleep` — tutto deterministico
  - ha capito che il 2° costruttore `InMemoryTtlCache(ttlSeconds, clock)` esiste per i test
- **Skill diagnostica test:** analizza log fallimento, propone fix
  - es: "stai mockando `bookDescriptionService.describeBook()` senza gestire il throw"

**✅ Check:**
- [ ] Aggancio emotivo: test li scrivo dopo = mai
- [ ] `BookFacadeTest` con `@Mock`/`@InjectMocks`, naming, AssertJ, "Il Nome della Rosa" da `data.sql`
- [ ] Agent: suite `BookService`, try-catch AI + fallback
- [ ] `./mvnw clean test`, self-healing
- [ ] Cache test: `Clock.fixed()`, `Optional.empty()`, no `Thread.sleep`
- [ ] Skill diagnostica: fix per mock `describeBook()`

---

## 7. Gestione del contesto (Slide 7 cont.) — ⏱ 4 min

**Principio:** qualità output = qualità contesto

**3 livelli di contesto:**
- **File aperti** — es: apri `BookService.java` → vede `BookRepository`, `BookDescriptionService`, try-catch AI, log italiani
- **`@workspace`** — scansiona tutto: 3 controller, 3 entity, facade, service, `data.sql`, `application.properties`
- **`#file:`** — specifichi tu. Es: `#file:docs/CR-AUDIOBOOKS-SPEC.md #file:BookController.java`

**Contesto ideale per feature audiobook:**
- `docs/CR-AUDIOBOOKS-SPEC.md` → cosa fare (endpoint, cache, 502)
- `BookController` + `BookFacade` + `BookService` → come farlo (pattern)
- `.github/copilot-instructions.md` → regole (naming, mapping, errori)
- → produce codice col **pattern identico**: `@RestController`, `@RequestMapping`, `@RequiredArgsConstructor`, delega facade → service

**Concetti avanzati:**
- **Prompt riutilizzabili** — `.prompt.md` condivisi nel team
- **Agenti specializzati** — `reviewer.agent.md` con competenze delimitate
- **Skill verticali** — workflow strutturati come `cr-af-spec-agent`

**✅ Check:**
- [ ] Principio: contesto = qualità
- [ ] 3 livelli: file aperti, `@workspace`, `#file:`
- [ ] Contesto audiobook: spec + pattern Book* + instructions
- [ ] Pattern replicato: `@RestController`, `@RequiredArgsConstructor`
- [ ] Prompt riutilizzabili, agenti, skill

---

## 8. Documentazione (Slide 8) — ⏱ 4 min

**Apertura:** "Alzi la mano chi ama documentare." (nessuno alza la mano)

### /doc
- Seleziona metodo → genera JavaDoc automatico
- **Esempio 1:** `BookDescriptionService.describeBook()` — ha `@UserMessage("Dammi una breve descrizione del libro '{{title}}' di {{author}} in 2-3 frasi.")`, parametri `@V("title")` e `@V("author")` → JavaDoc completo in 30 sec
- **Esempio 2:** `DurationParser.toSeconds(String duration)` — converte `"HH:MM:SS"` / `"MM:SS"` in secondi, fallback a `0`

### /explain
- Seleziona codice complesso → spiegazione in linguaggio naturale
- **Esempio:** `BookService.findBookById()` — flusso: `bookRepository.findById(id)` → se esiste, `new BookRTO(book)` → prova `bookDescriptionService.describeBook()` → try-catch → fallback `"[Descrizione AI non disponibile]"` — perfetto per onboarding

### Agent: documentazione progetto
- *"@workspace genera ARCHITECTURE.md con layer, flusso BookController → BookRepository, integrazione BookDescriptionService"*

**Messaggio chiave:** documentazione = parte del flusso, non peso a fine progetto

**✅ Check:**
- [ ] "Chi ama documentare?" (nessuno)
- [ ] `/doc` su `describeBook()` — `@UserMessage`, `@V("title")`, `@V("author")`
- [ ] `/doc` su `DurationParser.toSeconds()` — `HH:MM:SS` / `MM:SS`
- [ ] `/explain` su `findBookById()` — flusso: repository → AI → try-catch → fallback
- [ ] Agent: ARCHITECTURE.md con `@workspace`
- [ ] Documentazione = parte del flusso

---

## 9. Coding Agent, Skills e MCP (Slide 9) — ⏱ 5 min

### Coding Agent = contributore autonomo
- Esplora codebase — legge `BookController`, capisce pattern, lo replica
- Pianifica → scrive multi-file (controller, facade, service, DTO, test)
- Esegue terminale: `./mvnw clean test`, `./mvnw spring-boot:run`
- **Self-healing** — si corregge se qualcosa si rompe
- Genera PR "ready to merge"

### Custom Agents
- `reviewer.agent.md` in `.github/agents/`
  - `tools: [read, search]` — read-only
  - checklist: layer, logica fuori controller, `BibliotecaException`, mapping `new BookRTO(book)`, naming
  - output: ✅ Passes / ⚠️ Warnings / ❌ Violations
- Possibili: `@backend`, `@frontend`, `@devops` — ognuno col suo perimetro

### Skills = automazioni verticali
- **`cr-af-spec-agent`** in `.github/skills/` — workflow a 3 fasi:
  1. **AF** → `docs/CR-AUDIOBOOKS-AF.md` — contesto, user story, scope, RF1 ricerca, RF2 dettaglio tracce
  2. **SPEC** → `docs/CR-AUDIOBOOKS-SPEC.md` — architettura, contratti API, `InMemoryTtlCache` TTL 5 min
  3. **HANDOFF** → `docs/CR-AUDIOBOOKS-HANDOFF.md` + `CR-AUDIOBOOKS-SEQUENCE.md` — checklist, DoD
- Ore → minuti
- Altre: diagnostica test, diagrammi Mermaid, debug GitHub Actions

### MCP (Model Context Protocol)
- Agenti si connettono a **strumenti esterni**:
  - **Database SQL** — query H2 dalla chat
  - **MongoDB** — esplorare collezioni
  - **Jira** — leggere ticket, aggiornare, creare sotto-task
  - **Playwright** — test E2E nel browser
  - **Figma** — design → componenti
- "Un agente che legge il ticket Jira, scrive codice seguendo `copilot-instructions.md`, esegue test, aggiorna ticket. Non fantascienza — è il passo successivo."
- **"Non un tool che completa codice. Un membro digitale del team."**

**✅ Check:**
- [ ] Agent: contributore autonomo, 6 capacità, `./mvnw clean test`, self-healing, PR
- [ ] `reviewer.agent.md` — `tools: [read, search]`, checklist, report ✅/⚠️/❌
- [ ] Skill `cr-af-spec-agent` → 3 fasi: AF, SPEC, HANDOFF
- [ ] 4 doc prodotti: `CR-AUDIOBOOKS-AF/SPEC/HANDOFF/SEQUENCE.md`
- [ ] MCP: DB, Jira, Playwright, Figma
- [ ] "Membro digitale del team"

---

## 10. Chiusura (Slide 19) — ⏱ 4 min

**Recap — da assistente a collaboratore autonomo:**
- legge convenzioni: `copilot-instructions.md`, `test-conventions.instructions.md`
- pianifica su pattern reali: `BookController` → `BookFacade` → `BookService`
- scrive multi-file con mapping constructor-based
- esegue `./mvnw clean test`, self-healing
- documenta con `/doc` e `/explain`
- produce AF/SPEC/HANDOFF con skill `cr-af-spec-agent`
- si connette a DB, Jira, Playwright via MCP

**Messaggio chiave:** il valore non è nell'IA — è in **come la integriamo nel processo**
- `.github/`, `@workspace`, `#file:` — strumenti per far lavorare l'IA *con noi*, non *al posto nostro*
- Se istruita bene → replica pattern di `BookService` con try-catch + fallback
- Se usata a caso → codice generico

**Call to action:** "Domani prendete un vostro progetto, aprite VS Code, scrivete **`/init`**. Guardate cosa produce. Raffinatelo. È il primo passo."

**"Grazie a tutti. Se avete domande, sono qui."**

**✅ Check:**
- [ ] Recap con nomi reali di classi e file
- [ ] "Supporto cognitivo" — non sostituto
- [ ] Il valore è nell'integrazione nel processo
- [ ] Call to action: `/init`
- [ ] Ringraziamento + domande
