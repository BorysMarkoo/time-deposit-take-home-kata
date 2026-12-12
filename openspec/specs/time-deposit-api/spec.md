# time-deposit-api Specification

## Purpose

Exposes the stored time deposits over HTTP: one endpoint to read them and one to run the
interest calculation for all of them. Exactly two endpoints, documented with OpenAPI.

## Requirements

### Requirement: List time deposits
`GET /api/time-deposits` SHALL return a JSON array of deposits ordered by `id`. Each item has
`id`, `planType`, `balance`, `openedDate`, `lastInterestAppliedDate` and `withdrawals`
(each `id`, `amount`, `date`). Dates use `YYYY-MM-DD`.

#### Scenario: Deposit with withdrawals
- **WHEN** a client calls `GET /api/time-deposits`
- **THEN** the response is 200 with each deposit and its withdrawals

### Requirement: Bounded list size
The list endpoint SHALL accept optional `page` (default 0) and `size` (default 100, maximum
1000) parameters and return at most `size` deposits. Out-of-range values SHALL be rejected
with 400.

#### Scenario: Second page
- **WHEN** a client calls `GET /api/time-deposits?page=1&size=2` with 3 deposits stored
- **THEN** only the third deposit is returned

#### Scenario: Size above the maximum
- **WHEN** a client calls `GET /api/time-deposits?size=1001`
- **THEN** the response is 400

### Requirement: Update all balances
`POST /api/time-deposits/balance-updates` SHALL apply one interest run to every stored deposit
and return 204. The optional `asOfDate` (`YYYY-MM-DD`) SHALL default to today's date on the
server clock.

#### Scenario: Explicit date
- **WHEN** a client calls `POST /api/time-deposits/balance-updates?asOfDate=2024-06-30`
- **THEN** all deposits are updated as of 2024-06-30 and the response is 204

#### Scenario: Default date
- **WHEN** a client calls the endpoint without `asOfDate`
- **THEN** all deposits are updated as of today's server date

### Requirement: Bounded balance update
The balance update SHALL process deposits in fixed-size chunks, each committed on its own,
so memory use does not grow with the number of deposits. Results SHALL equal processing all
deposits at once.

#### Scenario: Chunk smaller than the data set
- **WHEN** the chunk size is 1 and 3 deposits are updated
- **THEN** the stored balances equal those of a single-chunk run

### Requirement: Exactly two endpoints
The service SHALL expose exactly these two business endpoints; OpenAPI documentation and
Swagger UI are also served.

#### Scenario: Swagger UI
- **WHEN** a user opens `/swagger-ui.html`
- **THEN** both endpoints are listed and can be called
