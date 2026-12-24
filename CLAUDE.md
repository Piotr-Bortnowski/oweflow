# OweFlow

Full-stack app for splitting group expenses (similar to Splitwise). Portfolio project for a
Software Engineer job search, so every significant decision must be explainable in an interview.
The author is proficient in Spring and Angular.

## How we work

- Very small increments. Each one ends with working code and passing tests, then stop so the
  author can review and understand it before the next one.
- Explain significant decisions: what, why, and what the alternative was.
- Code, commits and README are in English. Technical decisions are also described in the README.

## Git workflow

- **Claude never commits or pushes.** The author does both. Claude may create the branch, then leaves
  the changes in the working tree and suggests a commit message.
- GitHub Flow: one short-lived branch per increment, created from an up-to-date `main`
  (e.g. `feat/postgres-flyway`), merged through a pull request. No direct pushes to `main`.

## Stack

- Backend (`backend/`): Java 25, Spring Boot 4.2, Spring Security, Spring Data JPA, Maven wrapper
- Database: PostgreSQL 18, Flyway
- Frontend (`frontend/`): Angular 22, standalone components, signals, reactive forms
- Tests: JUnit, Mockito, Testcontainers
- Docker Compose, GitHub Actions, OpenAPI (springdoc)

Backend packages are by feature: `auth`, `user`, `group`, `expense`, `settlement`, `common`.
The split and greedy algorithms are plain Java without Spring.

## Commands

From the repo root:

- `docker compose up -d --wait` - start PostgreSQL on port 5432

From `backend/`, with `JAVA_HOME` pointing to JDK 25:

- `./mvnw verify` - build and run tests (Docker must be running; tests start their own database)
- `./mvnw spring-boot:run` - start on port 8080; health is at `/actuator/health`,
  Swagger UI at `/swagger-ui.html`, OpenAPI JSON at `/v3/api-docs`

From `frontend/`, with Node.js 26:

- `npm start` - dev server on port 4200; `proxy.conf.json` forwards backend paths to port 8080
- `npm test -- --watch=false` - run tests once (Vitest)
- `npm run build` - production build

## Domain rules

- Amounts are integers in minor units (`bigint` / `long`). Never float or double.
- Shares always sum to the expense amount. Remainder: sort participants by user ID, the first `r`
  pay one extra unit.
- Balances are computed, never stored:
  `paid - shares + settlements sent - settlements received`. They sum to zero within a group.
- Suggested transfers: greedy, largest debtor with largest creditor. At most `n-1` transfers, not
  necessarily the minimum.
- One currency per group, fixed at creation.

## Decisions

- **Auth:** server-side session in an `HttpOnly` cookie, stored in PostgreSQL (Spring Session), with
  CSRF protection. Not JWT: there is one same-origin frontend and logout must be immediate.
- **Access:** group data is for members only, enforced in the backend. Non-members get `404`, not
  `403`, so group existence is not revealed.
- **Permissions:** any member can edit or delete any expense. Only the debtor or creditor can record
  or undo a payment. Only the owner manages invitations.
- **Expense edits:** optimistic locking with `@Version`. The client sends back the version it read and
  it is compared explicitly. Force the version increment when only the shares change. Conflict: `409`.
- **Recording a payment:** lock the group row, recompute balances, return `409` if the amount exceeds
  the current debt. Partial payments are allowed.
- **Invitations:** `group_invitations` stores only a token hash, with expiry and revocation. Accepting
  twice is harmless.
- **Integrity:** composite foreign keys to `group_members` for the payer and both settlement parties.
  Share participants are checked in the service.
- **API:** errors use `ProblemDetail`. Balances and suggested transfers come from one endpoint, so
  they always reflect the same data.
- **Not in the MVP:** leaving a group, percentage and fixed splits, public demo, and the
  differentiator (WebSockets, multi-currency or receipt scanning).

## Conventions

- Never edit a migration that is already on `main`; add a new `V<n>__description.sql`.
- Tests that need Spring or the database use `@IntegrationTest`, so they share one context and one
  container. Pure logic gets plain unit tests.
- Frontend reads data with `httpResource` (signals). Check `hasValue()` before `value()`, which throws
  after a failed request. File names follow the 2025 style guide (`app.ts`, not `app.component.ts`).

## Database tables

`users`, `groups`, `group_members`, `group_invitations`, `expenses`, `expense_shares`, `settlements`.
IDs are `bigint identity`, timestamps are `timestamptz`.

## Roadmap

Stages 1 to 5 each include backend, UI and tests.

- [x] 0. Foundation
  - [x] Backend skeleton with health endpoint
  - [x] PostgreSQL in Compose, Flyway, Testcontainers
  - [x] GitHub Actions: backend build and tests
  - [x] Angular skeleton showing backend health, plus a frontend CI job
  - [x] OpenAPI / Swagger UI
- [ ] 1. Auth: register, login, logout, route guards
- [ ] 2. Groups: create, list, details, access check
- [ ] 3. Invitations: create, preview, accept, revoke
- [ ] 4. Expenses: split algorithm, CRUD, conflict handling
- [ ] 5. Balances: balances, greedy transfers, payments
- [ ] 6. Release: full Compose setup, end-to-end test, README
