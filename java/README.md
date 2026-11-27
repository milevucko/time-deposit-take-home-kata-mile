# XA Bank Time Deposit – Java solution

Spring Boot 4.1 / Java 25, hexagonal architecture, PostgreSQL with Liquibase, OpenAPI contract first.

## Run it

Requires JDK 25 and a running Docker daemon.

```bash
./mvnw spring-boot:test-run     # mvnw.cmd on Windows
```

This starts PostgreSQL in a Testcontainers container and seeds demo deposits (one per interest rule, see
`src/test/resources/db/demo/demo-data.sql`). The demo data lives in test resources only, so it never reaches a real
database. In IntelliJ, run `TestTimeDepositApplication` (under `src/test/java`) for the same setup.

### Against an external PostgreSQL

Point the app at any PostgreSQL instance with the standard Spring datasource variables. For example, to start one
with Docker:

```bash
docker run -d --name time-deposit-db -p 5432:5432 \
  -e POSTGRES_DB=timedeposit -e POSTGRES_USER=timedeposit -e POSTGRES_PASSWORD=timedeposit postgres:17
```

Then start the app:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/timedeposit \
SPRING_DATASOURCE_USERNAME=timedeposit \
SPRING_DATASOURCE_PASSWORD=timedeposit \
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
docker run -d --name time-deposit-db -p 5432:5432 `
  -e POSTGRES_DB=timedeposit -e POSTGRES_USER=timedeposit -e POSTGRES_PASSWORD=timedeposit postgres:17

$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/timedeposit"
$env:SPRING_DATASOURCE_USERNAME = "timedeposit"
$env:SPRING_DATASOURCE_PASSWORD = "timedeposit"
.\mvnw.cmd spring-boot:run
```

In IntelliJ, run `TimeDepositApplication` (under `src/main/java`) and add the same three variables under
*Run → Edit Configurations… → Environment variables*.

Liquibase creates the tables on startup. No demo data is loaded here, so `GET` returns an empty list until you insert
rows yourself.

Run all unit and integration tests with `./mvnw verify`.

## Call the endpoints via Swagger

The contract is `src/main/resources/openapi/time-deposits.yaml`. The controller interface and DTOs are generated
from it at build time.

1. Open <http://localhost:8080/swagger-ui.html>.
2. **GET `/time-deposits`**: *Try it out* → *Execute*. Returns every deposit with `id`, `planType`, `balance`,
   `days` and `withdrawals`.
3. **POST `/time-deposits/balance-updates`**: *Try it out* → *Execute*. Adds one month of interest to every
   deposit and returns `204 No Content`.
4. Run the GET again to see the new balances. With the demo data, deposits 2, 3 and 6 gain 0.83, 2.50 and 4.17;
   deposits 1, 4 and 5 sit on a boundary (30 days, 366 days, 45 days) and stay unchanged.

The same calls with curl:

```bash
curl http://localhost:8080/time-deposits
curl -X POST http://localhost:8080/time-deposits/balance-updates
```

## Design

```
adapter.in.web           TimeDepositController implements the generated TimeDepositsApi, maps domain → DTOs
application              GetTimeDepositsUseCase, UpdateBalancesUseCase (the use cases)
application.port.out     TimeDepositRepository, the outbound port the use cases depend on
domain                   InterestStrategy per plan type (basic, student, premium), Withdrawal
adapter.out.persistence  JPA entities + TimeDepositPersistenceAdapter implementing the port
config                   wires the framework-free use cases into Spring
```

- `TimeDepositCalculator.updateBalance` keeps its signature and behaviour, which characterization tests pin. It now
  picks an `InterestStrategy` by plan type instead of running an if/else chain, so adding a plan means adding one
  class.
- `domain` and `application` have no Spring, JPA or web imports. The port's `updateAllBalances` takes the balance update
  as a callback, so the transaction stays in the adapter.
- Scalability: GET loads deposits and withdrawals in one join-fetch query (an integration test guards against N+1).
  The update runs in one transaction with batched `UPDATE`s, and the adapter is the place to add chunking later.

## Assumptions

- A balance update adds exactly one month of interest. It does not advance `days`, because the requirements don't
  say it should.
- Withdrawals don't affect the interest calculation. The requirements only ask for them to be stored and returned.
- Money is stored as `NUMERIC(19, 2)`. Interest is already rounded to cents, so the adapter only rounds away
  floating-point noise (e.g. `1235.6000000000001` → `1235.60`) before storing.
- `balance` is a `double` in the API, matching the shared `TimeDeposit` class. Withdrawal `amount` is a decimal.
- `planType` is a free string. Unknown plan types get no interest, as in the original calculator.
- A null `planType` is treated as unknown, so it gets no interest. Within 30 days that matches the original. After
  30 days the original threw a `NullPointerException`, and 0 interest is the deliberate replacement. The app can't
  produce this case, because the column is `NOT NULL`.
- Withdrawals are returned oldest first (by date, then id).
- The README's table names (`timeDeposits`, `withdrawals`) are used unquoted, so PostgreSQL folds them to lower case.
- The balance update is a `POST`, not a `PUT`, because each call adds interest again, so it isn't idempotent.
- No input validation or error handling, as the README allows.

## AI setup

- **Tool:** [Claude Code](https://claude.com/claude-code) (CLI, model Claude Opus 5.5), used next to IntelliJ IDEA.
- **Rules:** the repository-root [`CLAUDE.md`](../CLAUDE.md) loads into every session. It imports the assignment
  (`README.md`) and the emailed assessment advice (`ASSESSMENT_ADVICE.md`) verbatim, and adds the architecture,
  testing and workflow rules: hexagonal layering, one strategy per plan, exactly two endpoints, characterization
  tests first, small atomic commits, and running `./mvnw verify` before declaring anything done.
- **Session continuity:** Claude Code's file-based memory records where work stopped and decisions already agreed,
  so a new session picks up the plan instead of re-deciding it.
- **Workflow:** I drive the design and the agent does the typing. I set the direction, review every line it writes,
  push back where the code falls short, and approve each commit. The agent proposes steps and explains the
  trade-offs, but the decisions are mine.
- **My decisions:**
  - The architectural constraints, set up front in `CLAUDE.md`: a core free of Spring, one strategy per plan, no
    Lombok, exactly two endpoints, characterization tests before any refactoring.
  - Design choices I made and can defend: hand-written mapping instead of MapStruct (two small mappings don't justify
    an annotation processor), and POST instead of PUT for the balance update (each call adds interest again, so it
    isn't idempotent).
  - Improvements that came from my own review of the generated code: extracting the repeated flat-rate formula into
    `FlatRateInterestStrategy`, renaming the port method to `updateAllBalances` because only balances are persisted,
    moving the port into `application.port.out` so the architecture shows in the package tree, and naming fields
    after their type for readability.
- **AI-assisted parts:** Claude Code wrote the first drafts of the characterization tests, the strategy classes, the
  persistence and web adapters, the integration tests and this README, to move quickly through boilerplate-heavy
  Spring and Liquibase setup. Every draft went through my review before it was committed.
