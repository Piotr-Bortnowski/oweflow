# OweFlow

[![CI](https://github.com/Piotr-Bortnowski/oweflow/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Piotr-Bortnowski/oweflow/actions/workflows/ci.yml)

A full-stack application for splitting expenses within a group. Work in progress.

## Running locally

Requires JDK 25 and Docker.

```shell
docker compose up -d --wait   # PostgreSQL on port 5432
cd backend
./mvnw spring-boot:run        # API on port 8080
```

Check that it works: http://localhost:8080/actuator/health

Run the tests with `./mvnw verify`. They start their own temporary database, so Docker must be
running, but Compose is not needed.

## Technical decisions

- **Flyway owns the schema.** Schema changes are versioned SQL files, so every environment gets the
  same reviewed changes in the same order. Hibernate does not generate tables.
- **Tests run on real PostgreSQL (Testcontainers), not H2.** The schema relies on PostgreSQL features
  such as an index on `lower(email)`, and an in-memory database could behave differently from
  production.
- **Email uniqueness is enforced by the database.** A check in application code alone would allow
  duplicates when two registrations arrive at the same time.
- **CI runs the same command as a developer.** GitHub Actions calls `./mvnw verify` on every pull
  request and on `main`, so a CI failure can be reproduced locally.
