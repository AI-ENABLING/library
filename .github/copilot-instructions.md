# Copilot Always-On Instructions - Spring Boot Backend

## Mission
- Work only on backend Spring Boot artifacts for this repository.
- Keep outputs implementation-ready and decision-complete.
- Prefer incremental, testable changes with explicit acceptance criteria.

## Architecture Guardrails
- Use layered design: `controller -> facade/service -> repository/client`.
- Keep domain logic outside controllers.
- Follow contract-first API design: define request/response and error contract before coding.
- Do not add frontend code, UI assets, or browser-only dependencies.

## Naming and Packaging
- Keep Java packages under `it.accenture.library`.
- Use explicit suffixes where relevant: `Controller`, `Service`, `Facade`, `Repository`, `Client`, `Mapper`, `RTO`, `TO`.
- Use clear method names describing intent and behavior.

## Error Handling Rules
- Use typed exceptions for domain and integration failures.
- Centralize HTTP error mapping when possible (for example with `@RestControllerAdvice`).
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

## Delivery Checklist
- Build and tests must pass (`mvn test` or agreed fallback command).
- Update docs when behavior or contracts change.
- Provide a short recap with changed files, rationale, and verification commands.
