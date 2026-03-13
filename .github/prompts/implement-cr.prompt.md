---
description: "Implement a Change Request from its SPEC and AF documents. Reads the spec, generates code step by step, runs tests, and produces a recap."
agent: "agent"
argument-hint: "CR name (e.g. AUDIOBOOKS)"
---
Implement the Change Request **$input** for this Spring Boot backend.

## Workflow

1. **Read specifications**
   - Load `docs/CR-$input-AF.md` (functional analysis)
   - Load `docs/CR-$input-SPEC.md` (technical specification)
   - Load `docs/CR-$input-HANDOFF.md` (definition of done and test matrix)
   - If a sequence doc exists, load `docs/CR-$input-SEQUENCE.md`

2. **Plan**
   - Create a todo list with all implementation steps in dependency order
   - Group: foundation → cross-cutting → integration → business logic → controller → tests

3. **Implement step by step**
   - Follow the architecture from [copilot-instructions](.github/copilot-instructions.md)
   - Work through each todo: mark in-progress → implement → mark completed
   - Do not skip tests — they are part of the CR deliverable

4. **Verify**
   - Run `./mvnw clean test` and confirm green build
   - If tests fail, fix issues before proceeding

5. **Recap**
   - List all created/modified files
   - Note any deviations from the SPEC and why
   - Provide verification commands
