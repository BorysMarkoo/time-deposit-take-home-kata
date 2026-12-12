# Time Deposit API – solution

Spring Boot 3 (Java 17) service around the original `TimeDepositCalculator`, with PostgreSQL, Flyway,
springdoc-openapi and Testcontainers. Assumptions are in [`../ASSUMPTIONS.md`](../ASSUMPTIONS.md),
AI usage in [`../AI_USAGE.md`](../AI_USAGE.md), the spec in [`../openspec/specs`](../openspec/specs).

## Run it

Needs JDK 17+ and Docker. From this `java/` folder:

```bash
docker compose up -d
```

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Flyway creates the tables on start-up. The `local` profile also loads sample data from `db/seed`
(without it, as in production, the tables stay empty): 6 deposits: each plan type, an old student
deposit, a young premium deposit, an unknown `gold` plan, and 3 withdrawals).
Stop with `Ctrl+C`, then `docker compose down -v` to remove the database.

## Test it

Needs Docker running (Testcontainers starts PostgreSQL itself):

```bash
./mvnw verify
```

The JaCoCo report is written to `target/site/jacoco/index.html`.

## Endpoints

Exactly two business endpoints (plus Swagger UI and `/actuator/health`):

| Method | Path | Purpose |
|--------|------|---------|
| `GET` | `/api/time-deposits?page=0&size=100` | List deposits with withdrawals, ordered by id. `page` ≥ 0, `size` 1–1000, both optional. |
| `POST` | `/api/time-deposits/balance-updates?asOfDate=2024-06-30` | Apply one month of interest to all deposits. `asOfDate` optional, defaults to today. Returns 204. |

### With Swagger UI

1. Start the app (see above) and open <http://localhost:8080/swagger-ui.html>.
2. Expand **GET /api/time-deposits**, click **Try it out**, then **Execute**. The seeded deposits are listed.
3. Expand **POST /api/time-deposits/balance-updates**, click **Try it out**, enter `2024-06-30` as `asOfDate`
   (or leave it empty for today), then **Execute**. The response code is **204**.
4. Run the GET again: deposits 1–3 have new balances and `lastInterestAppliedDate` = `2024-06-30`.
   Executing the POST again adds interest again (see Known risk).

The OpenAPI contract itself is at <http://localhost:8080/v3/api-docs>.

### With curl

```bash
curl 'http://localhost:8080/api/time-deposits'
```

```bash
curl -i -X POST 'http://localhost:8080/api/time-deposits/balance-updates?asOfDate=2024-06-30'
```

```bash
curl -i -X POST 'http://localhost:8080/api/time-deposits/balance-updates'
```

```bash
curl 'http://localhost:8080/api/time-deposits?page=1&size=2'
```

## Design

Hexagonal architecture, one Maven module, packages under `org.ikigaidigital`:

| Package | Contents |
|---------|----------|
| `domain` | `TimeDeposit`, `Withdrawal`, `TimeDepositCalculator` and `plan` (one `InterestPlan` per plan type). Pure Java. |
| `application` | Inbound ports `GetTimeDepositsUseCase`, `UpdateBalancesUseCase`; their services; outbound port `TimeDepositRepository`. Pure Java. |
| `adapter.in.web` | REST controller, response DTOs, OpenAPI annotations. |
| `adapter.out.persistence` | JPA entities, Spring Data repositories, hand-written mapper, the repository adapter. |
| `config` | Creates the pure-Java beans and the `Clock`. |

**Extensible interest rules.** `TimeDepositCalculator.updateBalance(List<TimeDeposit>, LocalDate)` is unchanged
from the outside. Inside, it looks up an `InterestPlan` by `planType` (unknown types earn nothing). A new plan is
one new class plus one map entry. Plans receive the whole deposit, so future rules can use withdrawals.
The characterization tests in `TimeDepositCalculatorTest` assert literal values taken from the original code
and pass unchanged after the refactor.

## Scalability

- **Stateless:** no in-memory state, so instances can be added behind a load balancer (`/actuator/health` for probes).
- **GET is bounded:** one page (max 1000) per request; withdrawals for the page come from one `IN (...)` query, never N+1.
- **Balance update is bounded:** deposits are read in chunks by keyset (`id > lastId ORDER BY id LIMIT n`),
  updated, and committed per chunk as one JDBC batch (`hibernate.jdbc.batch_size`, `order_updates`). Memory and
  transaction size do not grow with the table. Chunk size: `time-deposits.balance-update.chunk-size` (default 500).
  Chunking is safe because each deposit is calculated on its own; a test proves chunk sizes 1, 2 and 1000 store
  the same balances.
- **Not built (next steps):** run the update as an async or scheduled batch job (return 202) for very large tables;
  use a read replica for GET; guard against concurrent runs (below).

## Known risk: double interest

The calculator never reads `lastInterestAppliedDate`, so every POST adds one more month of interest – also for a
date that was already applied, and also when two instances run the update at the same time. This is the
production behaviour and is kept on purpose (see `ASSUMPTIONS.md`); a test documents it.

**Combined with chunking, a retry after a failure double-pays.** Each chunk commits on its own, and the update is
not idempotent. If a run fails part-way (database error, instance killed) and is retried, the deposits in the chunks
that were already committed get interest a second time; only the remaining deposits are paid once.

Suggested fix: skip deposits whose `lastInterestAppliedDate` already equals `asOfDate` (this makes a retry resume
where the failed run stopped), and let only one instance run the update at a time with a distributed lock (ShedLock
or a PostgreSQL advisory lock). It is not implemented because the calculator's behaviour must stay unchanged, and
it does add interest again today; changing that is a business decision.
