# Tasks

## 1. Pin the calculator

- [x] 1.1 Add characterization tests for the original calculator (age boundaries, unknown plan, HALF_UP, `lastInterestAppliedDate`, several deposits, two runs) with literal balances; verify `./mvnw test` passes against the untouched code
- [x] 1.2 Move the starter classes into `org.ikigaidigital.domain` (package change only); verify the tests still pass
- [x] 1.3 Refactor the calculator to one `InterestPlan` per plan type; verify the unchanged characterization tests pass

## 2. Project setup

- [x] 2.1 Turn `java/` into a Spring Boot 3 app with the Maven Wrapper, `docker-compose.yml` and application config; verify `./mvnw test` passes

## 3. Persistence

- [x] 3.1 Flyway `V1` schema and `V2` seed; add `Withdrawal` to the domain; verify the schema with the adapter test (Hibernate `validate`) and the seed with the end-to-end test
- [x] 3.2 JPA entities, repositories, mapper and adapter `findPage` loading withdrawals in one query; verify mapping, paging and statement count in an integration test
- [x] 3.3 Adapter `updateAll` with keyset chunks, per-chunk transactions and JDBC batching; verify chunk sizes 1, 2 and 1000 store identical balances

## 4. Application

- [ ] 4.1 `GetTimeDepositsUseCase` and `UpdateBalancesUseCase` services plus bean wiring; verify with unit tests on an in-memory fake repository

## 5. Web

- [ ] 5.1 Controller, DTOs and OpenAPI annotations for the two endpoints; verify with `@WebMvcTest` (JSON shape, explicit date, default date from a fixed clock, paging limits)

## 6. End to end and docs

- [ ] 6.1 `@SpringBootTest` + Testcontainers test: seed, POST, GET, literal balances; verify `./mvnw verify` passes
- [ ] 6.2 Write `ASSUMPTIONS.md`, `AI_USAGE.md` and the run/Swagger/curl section of the README; verify the documented commands work

## Workflow follow-up

- Archive the change with `openspec archive add-time-deposit-api` and verify the main specs exist.
