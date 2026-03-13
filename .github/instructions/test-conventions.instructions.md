---
description: "Use when writing, editing, or reviewing Java test classes. Covers test naming, assertions, mocking, and data patterns for Spring Boot backend tests."
applyTo: "src/test/**"
---
# Test Conventions — Spring Boot Backend

## Naming
- Test methods: `should_<expected>_when_<condition>()`
- Example: `should_returnZero_when_inputIsInvalid()`
- Test classes: `<Unit>Test` for unit tests, `<Unit>IT` for integration tests

## Assertions
- Use **AssertJ** (`assertThat(...)`) — not JUnit assertions
- Prefer specific assertions: `containsExactly`, `hasSize`, `isNull`, `isEqualTo`
- Chain assertions on the same subject: `assertThat(result).isNotNull().satisfies(r -> ...)`

## Mocking
- Use `@MockBean` for Spring-managed dependencies in `@WebMvcTest` / `@SpringBootTest`
- Use `@Mock` + `@InjectMocks` for plain unit tests (no Spring context)
- Mock external clients and AI services — **never call real network**
- Use `when(...).thenReturn(...)` for happy path; `when(...).thenThrow(...)` for error paths

## Test Data
- Keep test data **deterministic and readable** — no random values
- Declare constants or builder methods for reusable fixtures
- Use descriptive variable names: `validBookTO`, `expiredCacheEntry`

## Integration Tests (`@WebMvcTest`)
- Inject `MockMvc` to test controller endpoints
- Assert HTTP status, content type, and JSON body structure
- Test status codes: 200, 400, 404, 502 as applicable
- Verify service interactions with `verify(mockService).method(...)`

## Anti-patterns
- No `Thread.sleep` in tests unless testing time-based behavior with short TTL
- No `@SpringBootTest` when `@WebMvcTest` suffices (faster, isolated)
- No test logic in `@BeforeEach` beyond simple setup
- No tests depending on execution order
