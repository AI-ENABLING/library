# Discorso Companion — GitHub Copilot: Dallo Sviluppo Assistito allo Sviluppo Agentico

> **Scopo:** questo documento espande ogni punto del file `discorso.md` (speaker notes) con spiegazioni dettagliate, contesto tecnico e suggerimenti per l'esposizione orale. Usalo come riferimento di preparazione, non da leggere durante il webinar.

---

## 1. Introduzione (Slide 1) — ⏱ 4 min

### "Copilot NON è solo autocomplete → è un cambio di paradigma"

La percezione più comune di GitHub Copilot è che sia un "autocomplete evoluto" — scrivi mezza riga e lui la completa. In realtà Copilot è un sistema che comprende il contesto del progetto (struttura file, convenzioni di naming, pattern architetturali, dipendenze) e genera codice coerente con il tutto. L'autocomplete è solo la superficie: sotto c'è un modello che legge, ragiona e propone. Parlare di "cambio di paradigma" significa spostare l'attenzione dal gesto meccanico (completare una riga) alla relazione continua tra sviluppatore e assistente AI.

### "Complessità esplosa: stack articolati, microservizi, CI/CD, aspettative su qualità/sicurezza/velocità"

Il contesto è importante per motivare l'adozione. Oggi un developer deve gestire frontend, backend, database, pipeline CI/CD, sicurezza, test, documentazione — tutto simultaneamente. Le aspettative su delivery sono alte e il time-to-market è compresso. Copilot non elimina la complessità, ma la riduce: si occupa delle parti ripetitive e prevedibili, liberando il developer per le decisioni architetturali e di design che richiedono esperienza umana.

### Sottotitolo: "Dallo sviluppo assistito allo sviluppo agentico"

Questo è l'arco narrativo dell'intero webinar. **Assistito** = Copilot ti aiuta mentre scrivi (autocomplete, suggerimenti inline). **Agentico** = Copilot agisce per tuo conto: legge specifiche, crea file multipli, esegue test, si auto-corregge, genera Pull Request. Nel webinar si parte dal primo e si arriva al secondo, mostrando che è un'evoluzione naturale, non un salto nel vuoto.

### Progetto demo: library management

Il progetto è una applicazione Spring Boot 3.4.5 con Java 17 che gestisce una biblioteca. I tre domini sono:
- **Libri** (`Book` entity, `BookController`, `BookFacade`, `BookService`, `BookRepository`)
- **Utenti** (`User` entity, `UserController`, `UserFacade`, `UserService`, `UserRepository`)
- **Prestiti** (`Loan` entity con chiave composta `LoanPk`, `LoanController`, `LoanFacade`, `LoanService`, `LoanRepository`)

Include un'integrazione AI: `BookDescriptionService` è un'interfaccia LangChain4j annotata `@AiService` che chiama un modello Mistral su endpoint NVIDIA per generare descrizioni di libri. La classe `InMemoryTtlCache<K,V>` fornisce caching generico con TTL configurabile. Il database H2 è in-memory e viene popolato da `data.sql` con libri come "Il Nome della Rosa" di Umberto Eco e "I Promessi Sposi" di Alessandro Manzoni.

Presentare il progetto con nomi concreti di classi dà credibilità e permette al pubblico di seguire gli esempi successivi.

---

## 2. Agenda (Slide 2) — ⏱ 2 min

### "Percorso progressivo: dal semplice al complesso"

L'agenda è strutturata come una scala: si parte da cosa è Copilot (concettuale), si passa a come si usa (Ask/Plan/Agent), poi a come si configura (init + governance), come si testa, come si documenta, e infine si arriva alle features più avanzate (Agent autonomi, Skills, MCP). Ogni sezione costruisce sulla precedente. Esplicitare questo al pubblico li aiuta a non perdersi.

### I 7 punti dell'agenda

1. **Cos'è Copilot** — definizione e posizionamento (non un chatbot, ma un assistente nel tuo IDE)
2. **Modalità di utilizzo** — le tre modalità (Ask = chat, Plan = pianificazione, Agent = esecuzione autonoma)
3. **Avvio e inizializzazione** — il comando `/init` che analizza il progetto
4. **Governance delle istruzioni** — la cartella `.github/` come centro di comando
5. **Automazione dei test** — generazione e self-healing dei test
6. **Documentazione** — `/doc`, `/explain`, generazione automatica
7. **Skills, Agent avanzati e MCP** — workflow riutilizzabili e connessione a tool esterni

### "Non comandi a memoria, ma come cambia il modo di lavorare"

Questo è il framing chiave: il webinar non è un tutorial su "quali comandi scrivere". È un percorso su come il flusso di lavoro quotidiano di un developer cambia con Copilot — dal concepire una feature, al pianificarla, implementarla, testarla e documentarla.

---

## 3. Cos'è GitHub Copilot (Slide 3) — ⏱ 6 min

### "Vive dentro l'IDE — non è un tool esterno"

A differenza di ChatGPT o altri tool web-based, Copilot è integrato direttamente in VS Code (e altri IDE). Non devi fare copia-incolla tra browser e editor. Ha accesso diretto ai file aperti, alla struttura del progetto, alle configurazioni. Questo è un vantaggio enorme perché il contesto è sempre aggiornato e non devi spiegare all'AI cosa stai facendo — lei lo vede.

### Le 3 fonti di contesto

1. **Codice che stai scrivendo ora** — le righe correnti, il metodo in cui ti trovi, il file aperto. Copilot legge il cursore e il contesto immediato.
2. **Codice già nel progetto** — quando referenzi `@workspace` o apri file, Copilot vede le entity (`Book` con campi `title`, `author`, `isbn`; `User` con `name`, `surname`; `Loan` con chiave composta `LoanPk` di `userId` + `bookId`), le configurazioni in `application.properties` (porta 8080, H2, LangChain4j), i pattern architetturali.
3. **Commenti in linguaggio naturale** — un commento come `// cerca tutti i libri con titolo simile` viene interpretato da Copilot per generare il codice corrispondente.

### "Da pair programming a peer programming"

**Pair programming** classico: due developer, una tastiera, uno guida e l'altro revisiona. **Peer programming** con Copilot: tu sei il driver, Copilot è il navigator AI. La differenza è che il "collega" non si stanca, è sempre disponibile, e conosce milioni di pattern. Ma — punto cruciale — non capisce il dominio di business come te. Per questo resta un *peer*, non un *senior*.

### Le 4 capacità

1. **Genera codice** — autocomplete, blocchi interi, metodi completi
2. **Propone test** — unit test, edge case, mocking
3. **Suggerisce refactor** — semplificazione, extract method, rename coerente
4. **Aiuta documentazione** — JavaDoc, README, commenti esplicativi

### "Il developer resta il decision maker"

Questo è un messaggio politico importante in azienda: Copilot non sostituisce lo sviluppatore. Propone, ma sei tu che approvi, modifichi o rifiuti. La code review resta umana. Le decisioni architetturali restano umane. La responsabilità del codice in produzione resta umana. Copilot accelera l'esecuzione, non rimuove il giudizio.

### Arco evoluzione: AI → Gen AI → Copilots → Agents → ?

Questa è la timeline nella slide. **AI** = modelli statistici classici (recommendation, classificazione). **Gen AI** = modelli generativi (GPT, image gen). **Copilots** = AI assistive integrate in un tool (Copilot in VS Code, Copilot in Office). **Agents** = AI che agiscono autonomamente (pianificano, eseguono, si correggono). Il "?" indica che l'evoluzione non si ferma qui. Nel webinar ci si ferma agli Agents, mostrando che è il presente, non il futuro.

---

## 4. Modalità di utilizzo: Ask, Plan, Agent (Slide 4) — ⏱ 8 min

### 4a. Modalità Ask

#### "È una chat — fai domande, ottieni risposte"

La modalità Ask è il punto di ingresso più naturale. Apri il pannello chat di Copilot e scrivi in linguaggio naturale. Puoi chiedere spiegazioni sul codice, chiedere come funziona una libreria, chiedere suggerimenti. È bidirezionale: domandi e ti risponde.

#### "Non modifica file — perfetta per imparare e esplorare"

Questo è un punto di sicurezza importante: in modalità Ask, Copilot non tocca il codice. Non crea file, non modifica nulla. È safe al 100%. Per questo è ideale per onboarding di nuovi membri del team o per esplorare codice che non conosci.

#### Esempio: `InMemoryTtlCache`

Il file `InMemoryTtlCache.java` nel package `it.accenture.library.cache` è una cache generica `<K,V>` basata su `ConcurrentHashMap`. Ha due costruttori:
- `InMemoryTtlCache(long ttlSeconds)` — usa `Clock.systemUTC()` di default
- `InMemoryTtlCache(long ttlSeconds, Clock clock)` — accetta un `Clock` esterno

La domanda *"Perché accetta un Clock?"* è perfetta perché Copilot deve leggere il codice e spiegare che il metodo `isExpired(CacheEntry<?> entry)` confronta `entry.insertedAt().plusSeconds(ttlSeconds)` con `Instant.now(clock)`. Iniettando un `Clock.fixed()` nei test, puoi simulare il passaggio del tempo senza `Thread.sleep()`. Il record inner class `CacheEntry<V>(V value, Instant insertedAt)` memorizza il momento dell'inserimento.

Questo esempio mostra che Ask non è "solo una chat" — è in grado di leggere il codice, seguire le dipendenze, e spiegare pattern di design (Dependency Injection di `Clock` per testabilità).

### 4b. Modalità Plan

#### "Non scrive codice: ragiona e produce piano strutturato"

Plan è il passo intermedio: chiedi a Copilot di pianificare una feature e lui produce un piano testuale con: file da creare/modificare, ordine delle operazioni, dipendenze, endpoint, DTO, test da scrivere. Non tocca nessun file — è tutto ragionamento.

#### Esempio: CR Audiobooks

La Change Request Audiobooks è una feature reale del progetto demo. La user story è: "Come utente voglio cercare audiolibri pubblici senza registrazione". Prevede l'integrazione con l'API LibriVox (libreria di audiolibri di pubblico dominio).

I 2 endpoint sono:
- `GET /audiobooks/search?title=...&limit=...` — ricerca con paginazione
- `GET /audiobooks/{id}` — dettaglio singolo audiolibro con tracce

Quando Copilot in modalità Plan analizza questa richiesta, legge il pattern esistente nel progetto (`BookController` → `BookFacade` → `BookService` → `BookRepository`) e propone lo stesso pattern per audiobooks:
- `AudiobookController` strutturato come `BookController` (stesse annotazioni: `@RestController`, `@RequestMapping`, `@RequiredArgsConstructor`)
- `AudiobookFacade` che delega al service, come `BookFacade`
- `AudiobookService` con un client HTTP verso l'API LibriVox (al posto di `BookRepository`)
- Riuso di `InMemoryTtlCache` con TTL di 5 minuti per non sovraccaricare LibriVox
- Gestione errori con `BibliotecaException` mappata a HTTP 502 per errori upstream

"Prima di fare, pensiamo" — questa frase chiave comunica che Plan è un atto di progettazione, non di procrastinazione. È il momento in cui validi l'approccio prima di scrivere codice.

### 4c. Modalità Agent

#### "Il vero salto: l'Agent esegue"

L'Agent è la modalità più avanzata. Non si limita a suggerire o pianificare — agisce:
- **Modifica più file** contemporaneamente (controller, facade, service, DTO, test)
- **Esegue comandi terminale** come `./mvnw clean test` o `./mvnw spring-boot:run` per verificare che il codice compili e i test passino
- **Self-healing**: se un test fallisce, l'Agent analizza l'errore, modifica il codice, e ritenta. Questo ciclo continua fino al verde (o fino a un limite di tentativi)
- **Genera Pull Request**: alla fine crea una PR con descrizione, file modificati, e contesto

#### Esempio: implementazione Audiobooks

Quando dici all'Agent *"Implementa feature Audiobooks da docs/CR-AUDIOBOOKS-SPEC.md"*, lui:
1. Legge la specifica tecnica
2. Analizza il pattern Book* esistente
3. Crea tutti i file: `AudiobookController`, `AudiobookFacade`, `AudiobookService`, `LibriVoxClient`
4. Crea i DTO: `AudiobookRTO` (con costruttore da entity, come `BookRTO(Book book)` che copia `title`, `author`, `isbn`) e `AudiobookTO` (per le request)
5. Segue le convenzioni di `.github/copilot-instructions.md` — naming, layer, mapping, error handling
6. Esegue `./mvnw clean test` per validare

#### "Scala: chiedere → pianificare → delegare"

Le tre modalità formano una scala naturale. Inizi chiedendo (Ask), poi pianifichi (Plan), infine deleghi (Agent). In produzione userai tutte e tre, a seconda del contesto: Ask per esplorare codice legacy, Plan per feature complesse, Agent per implementazioni dove il pattern è chiaro.

---

## 5. Avvio e Governance del Progetto (Slide 5 + 6) — ⏱ 8 min

### 5a. Il comando /init

#### "In VS Code, scrivi `/init` nella chat"

`/init` è un comando built-in di Copilot Chat. Quando lo esegui, Copilot analizza l'intero progetto: legge la struttura delle directory, i nomi dei file e delle classi, il `pom.xml` (dipendenze Maven), `application.properties` (configurazioni), e produce un file `copilot-instructions.md` che descrive le convenzioni del progetto.

#### "Genera `copilot-instructions.md` — sempre attivo"

Il file generato finisce nella cartella `.github/` ed è **always-on**: Copilot lo legge automaticamente in ogni interazione, senza che tu debba citarlo esplicitamente. È la "memoria permanente" del progetto.

#### Cosa ha capito nel nostro progetto

- **Layer architetturale**: ha identificato la catena `BookController` → `BookFacade` → `BookService` → `BookRepository`. Questo è il pattern layered del progetto dove il Controller espone l'API REST, il Facade orchestra, il Service contiene la logica di business, e il Repository accede al database.

- **Mapping nei costruttori**: ha visto che `BookRTO` ha un costruttore `BookRTO(Book book)` che copia `title`, `author`, `isbn` dall'entity. E che `Book` ha un costruttore da `BookTO` per creare entity dai DTO di request. Niente MapStruct — tutto esplicito nei costruttori.

- **Log in italiano**: in `BookService.findBookById()`, i log sono: `log.info("findBookById chiamato con id={}", id)`, `log.info("Libro trovato: {} - {}", ...)`, `log.warn("Libro con id={} non trovato nel database", id)`. Copilot ha capito che i log di dominio vanno scritti in italiano — e continuerà a farlo per le nuove feature.

- **Test stack**: JUnit 5 + Mockito per mocking + AssertJ per asserzioni fluenti (`assertThat(result).isNotNull().extracting(...)`).

- **AI integration**: `BookDescriptionService` è un'interfaccia annotata `@AiService` con `@SystemMessage("Sei un assistente bibliotecario. Rispondi sempre in italiano.")` e `@UserMessage("Dammi una breve descrizione del libro '{{title}}' di {{author}} in 2-3 frasi.")`. I parametri sono iniettati con `@V("title")` e `@V("author")`. LangChain4j crea l'implementazione automaticamente.

- **Eccezioni**: `BibliotecaException` è l'eccezione di dominio unica, con un campo `customMessage`. Viene usata per errori di business e mappata centralmente a HTTP response.

#### "Da quel momento: ogni suggerimento è coerente col team"

Questo è il punto di forza: dopo `/init`, quando Copilot genera codice per una nuova feature, usa lo stesso naming (`*Controller`, `*Service`, `*RTO`, `*TO`), lo stesso pattern (constructor-based mapping), gli stessi log (italiano), lo stesso error handling (`BibliotecaException`). Basta codice generico stile StackOverflow.

### 5b. Cartella .github = centro di comando

#### `copilot-instructions.md` — istruzioni repository-wide

È il file principale. Contiene:
- **Tech stack**: Java 17, Spring Boot 3.4.5, Maven wrapper, H2 in-memory, LangChain4j 0.36.0 (NVIDIA/Mistral), SpringDoc OpenAPI 2.6.0
- **Architettura**: layer Controller → Facade → Service → Repository/Client, domain logic fuori dai controller
- **Naming**: suffissi obbligatori (`Controller`, `Service`, `Facade`, `Repository`, `Client`, `Mapper`, `RTO`, `TO`), package base `it.accenture.library`
- **Mapping**: constructor-based — `new BookRTO(bookEntity)` per entity → response, `new Book(bookTO)` per request → entity
- **Error handling**: `BibliotecaException` per errori di dominio, `@RestControllerAdvice` centralizzato, 502 per errori upstream con payload `error.code`, `error.message`, `error.traceId`
- **Delivery checklist**: `./mvnw clean test` deve passare, aggiorna docs se cambi i contratti

#### `.github/instructions/` — istruzioni path-scoped

Queste istruzioni si attivano **solo** quando Copilot lavora su file che matchano il pattern `applyTo`. Esempio: `test-conventions.instructions.md` ha `applyTo: src/test/**` — si attiva solo sui file di test.

Contenuto di `test-conventions.instructions.md`:
- **Naming**: `should_<expected>_when_<condition>` → es. `should_returnBookRTO_when_bookExists`
- **Asserzioni**: AssertJ (`assertThat(...)`, `.extracting(...)`, `.isEqualTo(...)`) — MAI `assertEquals`
- **Mocking**: `@Mock` + `@InjectMocks`, Mockito, `when(...)thenReturn(...)`
- **Dati test**: deterministici e leggibili — `validBookTO`, `expiredCacheEntry`, no dati random
- Si attivano solo quando lavori in `src/test/` — quando scrivi codice di produzione, Copilot non le vede

#### `.github/agents/` — agenti custom

`reviewer.agent.md` è un agente specializzato. Ha `tools: [read, search]` — solo lettura, non può modificare file. La sua checklist verifica:
- Rispetto del layer (logica non nel controller)
- Uso di `BibliotecaException` per errori di dominio
- Mapping constructor-based (`new BookRTO(book)`, non setter manuali)
- Naming corretto (suffissi `Controller`, `Service`, ecc.)
- Output: ✅ Passes / ⚠️ Warnings / ❌ Violations

#### `.github/skills/` — workflow riutilizzabili

Le skill sono automazioni verticali che insegnano a Copilot un workflow completo. Dettagli nella sezione 9. Il concetto chiave qui è che la cartella `.github/` è gerarchica: instructions → path-scoped instructions → agents → skills, con livelli crescenti di complessità e specializzazione.

#### "Più regole = più risultati prevedibili"

Senza regole, Copilot genera codice "generico" — corretto ma non allineato al progetto. Con regole esplicite in `.github/`, ogni suggerimento rispetta le convenzioni del team. Più le regole sono precise e ben strutturate, più l'output è prevedibile e conforme. È un investimento iniziale che si ripaga ad ogni interazione.

---

## 6. Automazione dei Test (Slide 7) — ⏱ 5 min

### "I test li scrivo dopo" → dopo = mai

Questa è un'apertura relatable: quasi tutti i developer hanno rimandato i test. L'obiettivo è mostrare che con Copilot i test diventano così facili da generare che non c'è più scusa per non scriverli.

### Con Ask: generazione test per `BookFacade`

`BookFacade` è nel package `it.accenture.library.facade` e inietta `BookService` tramite `@RequiredArgsConstructor` (Lombok genera il costruttore con tutti i campi `final`). Quando chiedi *"Genera test unitari mockando BookService"*, Copilot genera `BookFacadeTest` con:

- **Setup**: `@Mock BookService bookService` (mock del collaboratore) + `@InjectMocks BookFacade bookFacade` (injection automatica del mock)
- **Naming**: `should_returnBookRTO_when_bookExists()` — conforme a `test-conventions.instructions.md`
- **Stubbing**: `when(bookService.findBookById(1L)).thenReturn(expectedRTO)` — il mock restituisce un RTO predefinito
- **Assertion AssertJ**: `assertThat(result).extracting(BookRTO::getTitle).isEqualTo("Il Nome della Rosa")` — usa il titolo reale dal seed `data.sql`, non "Test Book"
- **Scenari multipli**: libro trovato, libro non trovato (return `null`), lista di tutti i libri

Il fatto che usi "Il Nome della Rosa" (dal `data.sql`) dimostra che Copilot ha letto il seed del database e genera dati di test coerenti con i dati reali.

### Con Agent: suite completa per `BookService`

`BookService` è più complesso di `BookFacade` perché contiene il try-catch per l'integrazione AI. Il metodo `findBookById()`:
1. Chiama `bookRepository.findById(id)`
2. Se vuoto → return `null` con warning `log.warn("Libro con id={} non trovato nel database", id)`
3. Se presente → crea `new BookRTO(book.get())`
4. Prova `bookDescriptionService.describeBook(title, author)` in un try-catch
5. Se OK → setta la descrizione
6. Se eccezione → fallback `"[Descrizione AI non disponibile]"` con `log.warn("Chiamata AI fallita...")`

L'Agent deve testare tutti questi rami: successo completo, libro non trovato, AI che fallisce. Genera l'intera suite, la esegue con `./mvnw clean test`, e se un test fallisce (es. ha dimenticato di mockare `bookDescriptionService`), si auto-corregge (**self-healing**) fino a quando tutti i test sono verdi.

### Esempio cache: test deterministico di `InMemoryTtlCache`

Questo è l'esempio più elegante di testabilità nel progetto. `InMemoryTtlCache` ha un costruttore che accetta `Clock`:

```java
InMemoryTtlCache(long ttlSeconds, Clock clock)
```

Nel test:
1. Crei un `Clock.fixed(Instant.parse("2024-01-01T00:00:00Z"), ZoneOffset.UTC)` — il tempo è fermo
2. Crei la cache: `new InMemoryTtlCache<>(60, clock)` — TTL 60 secondi
3. Inserisci: `cache.put("key", "value")` — l'entry ha `insertedAt = 2024-01-01T00:00:00Z`
4. Crei un nuovo Clock avanzato oltre il TTL (es. +120 secondi)
5. Chiami `cache.get("key")` → ritorna `Optional.empty()` perché `isExpired()` confronta `insertedAt.plusSeconds(60)` con `Instant.now(newClock)` e l'entry è scaduta

Niente `Thread.sleep()` — tutto è deterministico e istantaneo. L'Agent ha capito che il secondo costruttore esiste appositamente per i test.

### Skill diagnostica test

Quando un test fallisce, la skill analizza lo stack trace e i log per proporre un fix mirato. Esempio concreto: se hai mockato `bookService.findBookById()` ma non hai gestito che `bookDescriptionService.describeBook()` può lanciare un'eccezione, la skill identifica che il mock mancante causa un `NullPointerException` e suggerisce di aggiungere il stubbing.

---

## 7. Gestione del contesto (Slide 7 cont.) — ⏱ 4 min

### "Qualità output = qualità contesto"

Questa è la regola d'oro di Copilot. Se gli dai contesto sbagliato o insufficiente, il codice generato sarà generico. Se gli dai contesto preciso e ricco, il codice sarà specifico e aderente al progetto. Il contesto è l'input più importante — più del prompt stesso.

### I 3 livelli di contesto

#### 1. File aperti

I file che hai aperti nell'editor sono automaticamente parte del contesto di Copilot. Se apri `BookService.java`, Copilot vede: i campi `BookRepository` e `BookDescriptionService` (iniettati via costruttore), il try-catch nell'integrazione AI, i log in italiano, il pattern di mapping `new BookRTO(book.get())`. Aprire i file giusti è il modo più semplice per guidare Copilot.

#### 2. `@workspace`

Il tag `@workspace` dice a Copilot di scansionare l'intero progetto. Vede tutti e 3 i controller (`BookController`, `UserController`, `LoanController`), tutte e 3 le entity, tutti i facade e service, il file `data.sql` (con "Il Nome della Rosa", "I Promessi Sposi", "Il Signore degli Anelli", "1984", "Il Piccolo Principe"), le configurazioni in `application.properties`. È potente ma meno preciso dei file aperti — va usato quando vuoi una visione d'insieme.

#### 3. `#file:`

Il tag `#file:` ti permette di specificare esattamente quali file includere nel contesto. Es: `#file:docs/CR-AUDIOBOOKS-SPEC.md #file:BookController.java` dice a Copilot: "leggi la specifica audiobooks e il controller dei libri". È il modo più preciso per comporre il contesto.

### Contesto ideale per la feature audiobook

Per generare codice perfetto per gli audiobooks, il contesto ideale è:
- `docs/CR-AUDIOBOOKS-SPEC.md` → **cosa fare**: endpoint, parametri, response, cache, gestione errori
- `BookController` + `BookFacade` + `BookService` → **come farlo**: il pattern architetturale da replicare
- `.github/copilot-instructions.md` → **le regole**: naming, mapping, error handling, delivery checklist

Con questo contesto, Copilot produce codice con le stesse annotazioni (`@RestController`, `@RequestMapping`, `@RequiredArgsConstructor`), la stessa delega (controller → facade → service), lo stesso mapping (costruttori DTO), la stessa gestione errori (`BibliotecaException`).

### Concetti avanzati

- **Prompt riutilizzabili** (`.prompt.md`): file markdown che contengono prompt predefiniti. Condivisi nel repo, tutti nel team usano lo stesso prompt per task ricorrenti (es. "genera endpoint CRUD per una nuova entity").
- **Agenti specializzati**: come `reviewer.agent.md` — un "ruolo" Copilot con competenze e strumenti delimitati.
- **Skill verticali**: come `cr-af-spec-agent` — workflow multi-step che producono documenti strutturati.

---

## 8. Documentazione (Slide 8) — ⏱ 4 min

### "Alzi la mano chi ama documentare." (nessuno)

Apertura retorica che funziona perché è vera: documentare è universalmente percepito come un peso. L'obiettivo è mostrare che con Copilot il costo della documentazione si azzera quasi completamente.

### /doc — generazione JavaDoc

Il comando `/doc` genera JavaDoc per il metodo o la classe selezionata.

**Esempio 1: `BookDescriptionService.describeBook()`**

L'interfaccia ha:
- `@SystemMessage("Sei un assistente bibliotecario. Rispondi sempre in italiano.")`
- `@UserMessage("Dammi una breve descrizione del libro '{{title}}' di {{author}} in 2-3 frasi.")`
- Parametri: `@V("title") String title`, `@V("author") String author`
- Return: `String` (la descrizione generata)

Copilot genera un JavaDoc completo che descrive il comportamento del prompt, i parametri annotati con `@V`, il return type, e il contesto AI. In 30 secondi anziché 10 minuti.

**Esempio 2: `DurationParser.toSeconds(String duration)`**

Metodo statico utility che:
- Accetta una stringa in formato `"HH:MM:SS"` o `"MM:SS"`
- Splitta su `:` con `duration.trim().split(":")`
- Se 3 parti: `hours * 3600 + minutes * 60 + seconds`
- Se 2 parti: `minutes * 60 + seconds`
- Se `null`, blank, o formato invalido: ritorna `0`

Copilot genera il JavaDoc descrivendo i formati accettati, il fallback, e i possibili input invalidi.

### /explain — spiegazione in linguaggio naturale

Il comando `/explain` produce una spiegazione discorsiva del codice selezionato. Ideale per:
- **Onboarding** di nuovi membri del team
- **Code review** di codice complesso
- **Capire codice legacy** che non conosci

**Esempio: `BookService.findBookById()`**

Copilot spiega il flusso: "Il metodo cerca un libro per ID nel repository. Se non lo trova, logga un warning e ritorna null. Se lo trova, crea un BookRTO dal risultato, poi tenta di arricchirlo con una descrizione AI chiamando BookDescriptionService.describeBook(). Se la chiamata AI fallisce per qualsiasi eccezione, imposta una descrizione di fallback '[Descrizione AI non disponibile]' e logga il warning."

### Agent: documentazione progetto

Con `@workspace` puoi chiedere all'Agent di generare un intero `ARCHITECTURE.md` che descrive l'architettura, i layer, il flusso dati da `BookController` fino a `BookRepository`, l'integrazione con `BookDescriptionService`, il caching, e il modello dati. L'Agent legge tutto il progetto e produce un documento coerente.

### "Documentazione = parte del flusso, non peso a fine progetto"

Il messaggio chiave: con Copilot, /doc e /explain si usano *mentre* si sviluppa, non dopo. La documentazione cresce col codice, non viene aggiunta come afterthought.

---

## 9. Coding Agent, Skills e MCP (Slide 9) — ⏱ 5 min

### Coding Agent = contributore autonomo

L'Agent è la modalità più potente. Le sue 6 capacità:
1. **Esplora la codebase** — legge `BookController`, capisce il pattern REST, lo memorizza
2. **Pianifica** — produce un piano d'azione prima di scrivere
3. **Scrive multi-file** — crea controller, facade, service, DTO, test in un'unica sessione
4. **Esegue terminale** — `./mvnw clean test` per compilare e testare, `./mvnw spring-boot:run` per verificare il runtime
5. **Self-healing** — se un test fallisce, analizza l'errore, modifica il codice, riesegue. Ciclo fino al verde
6. **Genera PR** — crea una Pull Request "ready to merge" con descrizione e file modificati

### Custom Agents

`reviewer.agent.md` è il nostro agente di code review. Vive in `.github/agents/` ed è invocabile dal pannello `@reviewer`. Le sue caratteristiche:
- **Tools limitati**: `[read, search]` — può solo leggere e cercare nel codice, non può modificare nulla. Questo è un vincolo di sicurezza: l'agente di review non deve mai poter alterare il codice.
- **Checklist personalizzata**: verifica il rispetto del layer, che la logica sia nel service e non nel controller, che le eccezioni usino `BibliotecaException`, che il mapping sia constructor-based (`new BookRTO(book)`), che il naming sia corretto.
- **Output strutturato**: produce un report con ✅ Passes (tutto ok), ⚠️ Warnings (raccomandazioni), ❌ Violations (errori bloccanti).

Si possono creare agenti per ogni ruolo: `@backend`, `@frontend`, `@devops`, `@security` — ognuno con il proprio perimetro, i propri tools, e la propria checklist.

### Skills = automazioni verticali

La skill `cr-af-spec-agent` in `.github/skills/` è un workflow a 3 fasi per le Change Request:

**Fase 1: AF (Analisi Funzionale)** → produce `docs/CR-AUDIOBOOKS-AF.md`
- Contesto e obiettivi
- User story con criterio di accettazione
- Scope (in/out)
- Requisiti funzionali: RF1 ricerca audiolibri, RF2 dettaglio con tracce

**Fase 2: SPEC (Specifica Tecnica)** → produce `docs/CR-AUDIOBOOKS-SPEC.md`
- Architettura (layer, classi, dipendenze)
- Contratti API (endpoint, request/response, codici errore)
- Dettagli implementativi: `InMemoryTtlCache` con TTL 5 minuti, `BibliotecaException` → 502

**Fase 3: HANDOFF** → produce `docs/CR-AUDIOBOOKS-HANDOFF.md` + `CR-AUDIOBOOKS-SEQUENCE.md`
- Checklist di implementazione
- Definition of Done
- Diagramma di sequenza Mermaid

Quello che un team fa in ore di riunioni e documenti Word, la skill lo produce in minuti. Altre skill possibili: diagnostica test (analizza fallimenti), generazione diagrammi Mermaid, debug GitHub Actions.

### MCP (Model Context Protocol)

MCP è il protocollo che permette agli Agent di connettersi a strumenti esterni:
- **Database SQL** — fare query sulla H2 direttamente dalla chat di Copilot
- **MongoDB** — esplorare collezioni, leggere documenti
- **Jira** — leggere ticket, aggiornare stato, creare sotto-task automaticamente
- **Playwright** — eseguire test end-to-end nel browser
- **Figma** — leggere i design e generare componenti UI

Lo scenario visionario (ma già possibile): "Un agente che legge il ticket Jira, scrive codice seguendo `copilot-instructions.md`, esegue i test, e aggiorna il ticket con lo stato. Non è fantascienza — è il passo successivo."

**Frase di chiusura della sezione:** "Non un tool che completa codice. Un membro digitale del team." Questa frase riassume l'intero arco del webinar — dal completamento di righe a un collaboratore che legge, pianifica, esegue, e si integra nei processi aziendali.

---

## 10. Chiusura (Slide 19) — ⏱ 4 min

### Recap — da assistente a collaboratore autonomo

Il recap ripercorre l'arco del webinar con i riferimenti concreti al progetto:
- **Legge convenzioni**: `copilot-instructions.md` (repo-wide) e `test-conventions.instructions.md` (path-scoped `src/test/**`)
- **Pianifica su pattern reali**: replica il pattern `BookController` → `BookFacade` → `BookService` per nuove feature
- **Scrive multi-file**: genera controller, facade, service, DTO con mapping constructor-based (`new BookRTO(book)`, `new Book(bookTO)`)
- **Esegue test**: `./mvnw clean test`, self-healing se qualcosa fallisce
- **Documenta**: `/doc` per JavaDoc, `/explain` per spiegazioni, `@workspace` per ARCHITECTURE.md
- **Produce documentazione strutturata**: AF/SPEC/HANDOFF con la skill `cr-af-spec-agent`
- **Si connette a tool esterni**: DB, Jira, Playwright via MCP

### "Il valore non è nell'IA — è in come la integriamo nel processo"

Messaggio chiave della chiusura. Tre concetti:
1. **`.github/`**, **`@workspace`**, **`#file:`** — sono gli strumenti per far lavorare l'IA *con noi*, non *al posto nostro*
2. **Se istruita bene** → replica pattern come il try-catch di `BookService.findBookById()` con fallback `"[Descrizione AI non disponibile]"`
3. **Se usata a caso** → genera codice generico stile StackOverflow, senza rispettare le convenzioni del team

### Call to action

"Domani prendete un vostro progetto, aprite VS Code, scrivete **`/init`**. Guardate cosa produce. Raffinatelo. È il primo passo."

Il `/init` è volutamente scelto come call-to-action perché è:
- Immediato (30 secondi)
- Safe (non modifica codice esistente)
- Visibile (produce un file leggibile)
- Illuminante (mostra cosa Copilot ha capito del progetto)

### Chiusura

"Grazie a tutti. Se avete domande, sono qui."

Breve, professionale, apre alla sessione Q&A senza formalismo eccessivo.
