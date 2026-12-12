# Design

## Context

`java/` holds the original `TimeDeposit` and `TimeDepositCalculator` (pure Java, `double`
balances). See proposal.md for motivation and the specs for the required behaviour.
Reviewers value simple, explainable code; scalability is evaluated explicitly.

## Goals / Non-Goals

**Goals:** identical calculator results; extensible interest rules; a stateless service that
scales horizontally; bounded memory for both endpoints.

**Non-Goals:** fixing the double-interest behaviour; using withdrawals in the calculation;
authentication; messaging, caches or other extra infrastructure.

## Decisions

1. **Stack:** Spring Boot 3 (Java 17), Spring Data JPA, Flyway, PostgreSQL, springdoc-openapi,
   Testcontainers. Single Maven module.
2. **Hexagonal by packages:** `domain` (pure Java: deposit, withdrawal, calculator, plans),
   `application` (two use-case interfaces, their services, one outbound `TimeDepositRepository`
   port), `adapter.in.web`, `adapter.out.persistence`, and `config` that wires the pure-Java
   classes as beans. Dependencies point inward. Alternative (annotating services with
   `@Service`) rejected to keep `domain` and `application` framework-free.
3. **Strategy per plan:** `InterestPlan` with `BasicPlan`, `StudentPlan`, `PremiumPlan`, looked up
   by `planType` in a map; unknown types fall back to a zero-interest plan. Each plan keeps the
   exact `balance * rate / 12` double expression, and the calculator keeps
   `new BigDecimal(interest).setScale(2, HALF_UP)`, so results are bit-identical.
   Alternative (a rule table / enum) rejected: harder to extend with non-linear rules.
4. **"Today":** a `java.time.Clock` bean; the controller resolves a missing `asOfDate` with
   `LocalDate.now(clock)`. Tests use a fixed clock.
5. **POST, not PUT,** for the balance update: each call adds interest again, so it is not idempotent.
6. **GET paging:** `page`/`size` (default 100, max 1000) on an `ORDER BY id` query; the response
   stays a plain array. Withdrawals of a page are loaded in one `IN (...)` query (no N+1).
7. **Chunked update:** the persistence adapter walks deposits by keyset (`id > lastId ORDER BY id
   LIMIT n`), applies the calculator to each chunk inside its own transaction, and lets Hibernate
   flush the changed rows with JDBC batching (`batch_size`, `order_updates`). The port method is
   `updateAll(Consumer<List<TimeDeposit>>)`: the application decides *what* changes, the adapter
   decides *how* it is read and written. Chunk size is configurable. Safe because each deposit is
   calculated independently. Keyset beats `OFFSET`, which gets slower on every page.
8. **Persistence mapping:** hand-written mapper; entities use the exact camelCase names with
   globally quoted identifiers. `withdrawals.timeDepositId` is a plain column (no JPA
   association) so loading stays explicit. Balances are `NUMERIC(19,2)`; the domain keeps
   `Double`, converted with `BigDecimal.valueOf(x).setScale(2, HALF_UP)` when stored.

## Risks / Trade-offs

- [Double interest: every POST adds a month again; two instances running at once also double-pay]
  → Kept on purpose (behaviour must not change). Future fix: skip deposits whose
  `lastInterestAppliedDate` already covers the month, plus a distributed lock (ShedLock or a
  Postgres advisory lock) so only one instance runs the update.
- [Very large tables make the POST request long-running] → Chunks keep memory flat; next step is
  to run the update as an async/scheduled batch job and return 202.
- [A failure mid-run leaves earlier chunks committed] → Acceptable today; with the idempotency
  guard above, a re-run would resume safely.
- [Read load] → The app is stateless; GET can later use a read replica.
- [`double` arithmetic] → Kept for identical results; the DB stores exact 2-decimal values.

## Migration Plan

Flyway `V1` creates the schema, `V2` seeds sample data. Rollback = drop the database (new service).
