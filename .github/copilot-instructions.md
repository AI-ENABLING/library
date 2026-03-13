# Copilot Always-On Instructions — Spring Boot Backend

## Mission
- Work only on backend Spring Boot artifacts for this repository.
- Keep outputs implementation-ready and decision-complete.
- Prefer incremental, testable changes with explicit acceptance criteria.

## Tech Stack
- **Java 17**, **Spring Boot 3.4.5**, **Maven** (wrapper: `./mvnw` or `mvnw.cmd`)
- **H2** in-memory database (`spring.jpa.hibernate.ddl-auto=create`, seed via `data.sql`)
- **LangChain4j 0.36.0** — AI enrichment via NVIDIA endpoint (Mistral model)
- **SpringDoc OpenAPI 2.6.0** — Swagger UI at `/swagger-ui.html`
- **Lombok** — `@Data`, `@RequiredArgsConstructor`, `@Slf4j` throughout

## Build and Test
```shell
./mvnw clean test          # compile + run tests
./mvnw spring-boot:run     # start locally on port 8080
```
- H2 console: `http://localhost:8080/h2-console` (user: `admin`, password: `admin`)
- Swagger: `http://localhost:8080/swagger-ui.html`

## Architecture Guardrails
- Use layered design: `Controller → Facade → Service → Repository/Client`.
- Keep domain logic outside controllers.
- Follow contract-first API design: define request/response and error contract before coding.
- Do not add frontend code, UI assets, or browser-only dependencies.

## Naming and Packaging
- All Java packages under `it.accenture.library`.
- Use explicit suffixes: `Controller`, `Service`, `Facade`, `Repository`, `Client`, `Mapper`, `RTO`, `TO`.
- **TO** = input DTO (request body), **RTO** = output DTO (response body).
- Use clear method names describing intent and behavior.

## Mapping Convention
- Entity ↔ DTO mapping is **constructor-based** (no MapStruct).
  - `new BookRTO(bookEntity)` for entity → response.
  - `new Book(bookTO)` for request → entity.
- Keep mapping logic in constructors or dedicated `Mapper` classes — never in controllers.

## AI Integration Pattern
- `BookDescriptionService` is a LangChain4j `@AiService` interface with `@SystemMessage` / `@UserMessage`.
- AI calls are wrapped in try-catch in the service layer; on failure set a fallback value, never propagate to HTTP 500.
- AI enrichment runs only on single-item fetches, not list endpoints.

## Error Handling Rules
- Use typed exceptions for domain and integration failures (e.g. `BibliotecaException`).
- Centralize HTTP error mapping with `@RestControllerAdvice` when possible.
- For upstream provider failures, return `502 Bad Gateway` with coherent payload:
  - `error.code`
  - `error.message`
  - optional `error.traceId`

## Validation and Input Safety
- Validate request inputs early (`@Valid`, bean validation annotations, and explicit checks for query params).
- Reject invalid parameters with deterministic messages and status codes.
- Keep null-handling explicit in mapping and integration layers.

## Integration Rules
- External API clients must enforce timeout and controlled retries only when explicitly required.
- Isolate provider-specific payloads from internal API contracts via dedicated mapper classes.
- Cache policy must be explicit (key strategy, TTL, invalidation behavior).

## Testing Strategy
- No flaky tests and no real network in tests.
- Unit tests for parsing, mapping, and cache TTL logic.
- Integration tests for REST endpoints with mocked upstream dependencies.
- Keep test data deterministic and readable.
- Use JUnit 5
 + Mockito + AssertJ (standard Spring Boot test stack).

## Logging
- Use SLF4J via Lombok `@Slf4j` (or `LoggerFactory.getLogger`).
- Log at method entry with parameters at `INFO` level; warnings for fallback paths.
- Domain log messages are in Italian — keep them consistent with existing style.

## Delivery Checklist
- Build and tests must pass: `./mvnw clean test`.
- Update docs when behavior or contracts change.
- Provide a short recap with changed files, rationale, and verification commands.
- See `docs/` for change-request specifications (AF, SPEC, HANDOFF, SEQUENCE).
