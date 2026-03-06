---
name: cr-af-spec-agent
description: Use when the user needs a reusable workflow to produce Analisi Funzionale, technical specification, and implementation handoff for a Spring Boot Change Request.
---

# CR AF -> SPEC -> IMPLEMENTATION

## When to use
- User asks to structure a Change Request before coding.
- User wants AF and technical spec as two separate artifacts.
- User wants a third agent prompt to implement the CR with clear DoD and tests.

## Required inputs
- CR text (user story, constraints, acceptance needs).
- Repository baseline (existing endpoints, architecture, tech stack).
- Explicit scope boundaries (in scope / out of scope).

## Workflow (3 phases)
1. **AF phase**
   - Build AF from CR using [`references/af-template.md`](references/af-template.md).
   - Ensure requirements are observable and testable.
   - Avoid implementation details.
2. **SPEC phase**
   - Generate technical spec from AF using [`references/spec-template.md`](references/spec-template.md).
   - Produce decision-complete contracts, components, and test strategy.
   - Keep full alignment with AF scope.
3. **IMPLEMENTATION HANDOFF phase**
   - Produce implementer package using [`references/handoff-checklist.md`](references/handoff-checklist.md).
   - Attach prompt for execution agent and explicit Definition of Done.
   - Include expected final output format (files changed, tests, recap).

## Output package
- AF document (`docs/...AF...md`)
- Technical spec (`docs/...SPEC...md`)
- Sequence/behavior mockup (`docs/...SEQUENCE...md`)
- Reusable prompts (`.github/prompts/...`)
- Handoff checklist for implementer agent

## Quality gates
- AF and SPEC must match on endpoint scope and error model.
- Non-functional requirements must be measurable (timeout, cache TTL, test isolation).
- No open critical decisions left to implementer.
- Artifacts must be concise, backend-only, and immediately executable by an implementation agent.
