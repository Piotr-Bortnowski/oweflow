# OweFlow

[![CI](https://github.com/Piotr-Bortnowski/oweflow/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Piotr-Bortnowski/oweflow/actions/workflows/ci.yml)

A full-stack application for splitting expenses within a group. Work in progress.

## Running locally

Requires JDK 25, Node.js 26 and Docker.

```shell
docker compose up -d --wait   # PostgreSQL on port 5432
cd backend
./mvnw spring-boot:run        # API on port 8080
```

In a second terminal:

```shell
cd frontend
npm ci
npm start                     # UI on port 4200
```

Open http://localhost:4200. The page shows whether the backend is up.

API documentation (Swagger UI): http://localhost:8080/swagger-ui.html

## Tests

- Backend: `./mvnw verify` in `backend/`. The tests start their own temporary database, so Docker must
  be running, but Compose is not needed.
- Frontend: `npm test` in `frontend/`.

## Technical decisions

- **Flyway owns the schema.** Schema changes are versioned SQL files, so every environment gets the
  same reviewed changes in the same order. Hibernate does not generate tables.
- **Tests run on real PostgreSQL (Testcontainers), not H2.** The schema relies on PostgreSQL features
  such as an index on `lower(email)`, and an in-memory database could behave differently from
  production.
- **Email uniqueness is enforced by the database.** A check in application code alone would allow
  duplicates when two registrations arrive at the same time.
- **The browser sees one origin.** The Angular dev server forwards backend requests to port 8080, so
  the backend needs no CORS configuration.
- **API documentation is generated from the code.** springdoc builds the OpenAPI description from the
  controllers, so it cannot drift from the real endpoints the way a hand-written file can.
- **CI runs the same commands as a developer.** GitHub Actions builds and tests both apps on every pull
  request and on `main`, so a CI failure can be reproduced locally.
