# time-deposit-storage Specification

## Purpose

Stores time deposits and their withdrawals in a relational database, with a schema that
matches the assignment and seed data for local use.

## Requirements

### Requirement: Schema
The database SHALL have tables `timeDeposits` (`id`, `planType`, `openedDate`,
`lastInterestAppliedDate` nullable, `balance`) and `withdrawals` (`id`, `timeDepositId`
referencing `timeDeposits.id`, `amount`, `date`). Money columns hold 2 decimal places.

#### Scenario: Fresh database
- **WHEN** the application starts against an empty database
- **THEN** both tables exist with these columns

### Requirement: Seed data
A fresh database started with the `local` profile SHALL contain sample deposits covering `basic`, `student`, `premium` and an
unknown plan type, with some withdrawals. Seeding SHALL NOT be an endpoint and SHALL NOT run
without that profile.

#### Scenario: Seeded deposits
- **WHEN** a client lists deposits on a fresh database with the `local` profile
- **THEN** each plan type, an unknown type and some withdrawals are present

### Requirement: Persisted balance precision
Balances SHALL be stored rounded to 2 decimal places, half-up.

#### Scenario: Update persisted
- **WHEN** a balance update runs
- **THEN** each new balance and `lastInterestAppliedDate` is stored with 2 decimals
