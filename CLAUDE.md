# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

This is a take-home refactoring kata (XA Bank Time Deposit). Two source documents carry equal weight, and their rules override any default habits. Both are imported below, so they load into every session:

- The assignment: @README.md
- The assessment advice received by email: @ASSESSMENT_ADVICE.md

Follow the advice's order of work: requirements → code analysis → identify issues → tests → coverage review → refactoring → architecture and dependency review → dead code removal → final code review → full test suite run. Explain the *why* behind each step, and fix critical problems before cosmetic ones. A refactor must improve the code's quality. Renaming alone doesn't count.

The repo ships starter code in five languages. **Only `java/` is being developed.** Leave `kotlin/`, `typescript/`, `python/` and `c#/` untouched.

Graders reward understanding the problem, spotting weaknesses in the existing code and making well-reasoned decisions. They do not reward volume of code or sophisticated architecture. A 1-hour live session follows, where the solution is extended with new requirements. So the code must be easy to extend, and every line must be explainable.

## Tech stack

- Java 25, Maven 3.9 via the Maven Wrapper (`./mvnw`, or `mvnw.cmd` on Windows), Spring Boot 4.1 (`spring-boot-starter-parent` manages dependency versions; add each starter only when a feature needs it)
- PostgreSQL, with schema managed by Liquibase
- OpenAPI contract-first: the spec lives in `src/main/resources/openapi/`, and controller interfaces and DTOs are generated from it. Swagger UI is served via springdoc.
- Testing: JUnit 5, AssertJ, Spring Boot Test, Testcontainers (PostgreSQL). Use Mockito sparingly.

## Commands (run from `java/`)

- Compile all code including tests: `./mvnw test-compile`
- Run unit and integration tests: `./mvnw verify`
- Run a single test: `./mvnw test -Dtest=TimeDepositCalculatorTest#methodName`
- Run the app locally: `./mvnw spring-boot:test-run` starts PostgreSQL via Testcontainers and seeds demo data (`demo` profile, test resources only). Swagger UI is at `/swagger-ui.html`.
- Testcontainers tests need a running Docker daemon.

## Existing domain code (`org.ikigaidigital`)

- `TimeDeposit` holds `id`, `planType` (`"basic"`, `"student"` or `"premium"`), `Double balance` and `days`. It is the **shared class**. Do not change or remove its public constructor, getters or `setBalance`.
- `TimeDepositCalculator.updateBalance(List<TimeDeposit>)` is correct by definition, so preserve its behavior exactly. It mutates each deposit by adding one month of interest:
  - No interest when `days <= 30`, for every plan.
  - basic: 1% / 12
  - student: 3% / 12, only while `days < 366`
  - premium: 5% / 12, only while `days > 45`
  - Unknown plan types get 0 interest.
  - The **interest** (not the resulting balance) is rounded to 2 decimals with `BigDecimal` HALF_UP, converted back to `double`, and added to the balance.
- Known weaknesses to fix in the refactor:
  - The if/else chain on magic strings violates open/closed.
  - The existing test only asserts `1 == 1`.

## Architecture rules (hexagonal)

- Dependencies point inward: `adapter.in.web` → `application` (use cases and ports) → `domain`. `adapter.out.persistence` implements the outbound ports.
- `domain` and `application` contain **no** Spring, JPA or web imports.
- Interest rules are one strategy per plan type, selected by plan type. Adding a plan means adding a class, not editing a conditional. `TimeDepositCalculator.updateBalance` keeps its signature and delegates to these strategies.
- Never expose JPA `@Entity` classes outside the persistence adapter. Map entities to domain objects there, and map domain objects to the generated API DTOs in the web adapter. Use `record`s for value and DTO types where practical.
- Use constructor injection only. No field `@Autowired`, and no Lombok.
- Build **exactly two** endpoints and never add a third:
  1. Update all balances.
  2. Get all deposits, returning `id`, `planType`, `balance`, `days` and `withdrawals`.
- Tables:
  - `timeDeposits(id PK, planType, days, balance)`
  - `withdrawals(id PK, timeDepositId FK, amount, date)`
- Don't edit a Liquibase changeset once it is committed. Add a new one instead.
- Scalability: avoid N+1 queries. Load withdrawals for all deposits in one query or a join fetch. Run the balance update in one transaction with batched writes, and keep the design open to paging or chunking. Don't build paging or async machinery until a requirement asks for it.
- Don't add abstractions that have no current purpose. Don't handle invalid input or exceptions; the README says this is not required.

## Testing rules

- Write characterization tests that pin the calculator's exact current output **before** refactoring it.
- Test every boundary:
  - All plans: 29, 30 and 31 days.
  - Premium: 45 and 46 days.
  - Student: 365 and 366 days.
  - Unknown plan types.
  - Rounding at the HALF_UP edge.
- Use descriptive test names and assert real outcomes. Don't assert that a mock was called, and don't write redundant tests.
- Interest strategies and use cases get plain unit tests. Persistence and endpoints get Testcontainers-backed integration tests.
- Coverage is a guide, not a goal.

## Workflow rules (CRITICAL)

- Work in small steps, and run the affected tests after each change.
- Before declaring a task done, run `./mvnw verify`. If it fails, read the output, fix the cause and re-run until it passes.
- Make one logical change per commit (atomic commits). Commit only when the user asks.
- When a requirement is ambiguous, ask the user first, since they relay the interviewer. If the user says to proceed, make an assumption and state it in a code comment. Also add it to the assumptions list in `java/README.md`.
- Remove dead code, unused members and leftover scaffolding before finishing.
- `java/README.md` must document how to call both endpoints via Swagger, the assumptions made, and the AI setup. The AI setup covers tools, this `CLAUDE.md` and which parts were AI-assisted and why. Update it as work progresses.
- Work only in the user's fork. Never open PRs against `ikigai-digital`.
