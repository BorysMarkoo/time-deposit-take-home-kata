# Proposal

## Why

XA Bank's `TimeDepositCalculator` works in production but has no API and no persistence around it.
We need a small, scalable service that stores time deposits, exposes them over REST, and applies
the existing interest calculation to all deposits — without changing a single calculated balance.

## What Changes

- Pin the current calculator behaviour with characterization tests (literal expected balances).
- Refactor the calculator internals to one strategy per plan type so new interest rules can be
  added without touching the loop. Public contract and results stay identical.
- Add PostgreSQL persistence (`timeDeposits`, `withdrawals`) managed by Flyway, with seed data.
- Add exactly two REST endpoints, documented with OpenAPI / Swagger UI:
  - `GET /api/time-deposits` — list deposits with withdrawals (paged, plain JSON array).
  - `POST /api/time-deposits/balance-updates?asOfDate=` — apply one interest run to all deposits.
- Process balance updates in fixed-size chunks so memory and transaction size stay bounded.
- The known "double interest" behaviour (each call adds another month) is kept on purpose and
  documented as a risk.

## Capabilities

### New Capabilities
- `interest-calculation`: how one interest run changes a deposit's balance and
  `lastInterestAppliedDate` (rules of the existing calculator, preserved exactly).
- `time-deposit-api`: the two HTTP endpoints, their parameters, response shape and scalability limits.
- `time-deposit-storage`: the database schema, seed data and how balances are persisted.

### Modified Capabilities

None (no existing specs).

## Impact

- `java/` only: becomes a Spring Boot 3 application (Java 17) with hexagonal packages.
- New runtime dependency: PostgreSQL (`docker-compose.yml` for local runs).
- Tests need Docker (Testcontainers).
- Other language folders are untouched.
