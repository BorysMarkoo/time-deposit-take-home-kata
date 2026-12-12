# interest-calculation Specification

## Purpose

Defines how one interest run changes each time deposit. These are the rules of the existing
production calculator; they must be preserved exactly.

## Requirements

### Requirement: Monthly interest per plan type
One run SHALL add one month of interest, `balance × annualRate / 12`, rounded to 2 decimals
half-up, to every eligible deposit. Age is the whole days between `openedDate` and the as-of date.
basic: 1%, age > 30. student: 3%, 30 < age < 366. premium: 5%, age > 45.

#### Scenario: Basic deposit older than 30 days
- **WHEN** a basic deposit of 10000.00 that is 31 days old is updated
- **THEN** its balance is 10008.33

#### Scenario: Student deposit at 366 days
- **WHEN** a student deposit of 10000.00 that is 366 days old is updated
- **THEN** its balance stays 10000.00

#### Scenario: Premium deposit at 45 days
- **WHEN** a premium deposit of 10000.00 that is 45 days old is updated
- **THEN** its balance stays 10000.00

#### Scenario: Half-up rounding
- **WHEN** the interest is exactly 0.125
- **THEN** 0.13 is added

### Requirement: Unknown plans earn nothing
A deposit whose plan type is not exactly `basic`, `student` or `premium` (case-sensitive) SHALL
keep its balance.

#### Scenario: Unknown plan type
- **WHEN** a deposit with plan type `gold` is updated
- **THEN** its balance and `lastInterestAppliedDate` are unchanged

### Requirement: Recording the interest date
When the unrounded interest of a run is greater than zero, the run SHALL set
`lastInterestAppliedDate` to the as-of date; otherwise the field SHALL stay unchanged.

#### Scenario: Interest applied
- **WHEN** a basic deposit 31 days old is updated as of 2024-02-01
- **THEN** `lastInterestAppliedDate` is 2024-02-01

#### Scenario: No interest
- **WHEN** a deposit that earns no interest is updated
- **THEN** `lastInterestAppliedDate` keeps its previous value

### Requirement: Every run adds interest
Each run SHALL add interest again, even for an as-of date that was already applied
(known behaviour, kept on purpose).

#### Scenario: Two runs for the same date
- **WHEN** a premium deposit of 10000.00, 60 days old, is updated twice for the same date
- **THEN** its balance is 10083.51
