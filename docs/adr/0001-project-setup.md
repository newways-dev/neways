# 0001. Project setup and local environment

- Status: accepted
- Date: 2026-12-06

Routine setup choices, grouped in one record because none of them is likely to change on its own. The choices with real trade-offs have their own records (Java and Spring Boot: 0002, database migrations: 0003).

## Repository: one repository with backend/ and frontend/

The backend (Spring Boot) and the frontend (Next.js) change together, because the frontend uses a TypeScript client generated from the backend's OpenAPI description.

- Options: two repositories, or one repository with `backend/` and `frontend/` folders.
- Decision: one repository named `neways` (spelled this way everywhere). The root `.gitignore` is an allow-list, so unrelated local files are never committed by accident.
- Consequences: a change that touches both the API and the client is a single commit. The price is that each part still has its own build.

## Build tool: Maven

- Options: Maven, or Gradle (Groovy or Kotlin DSL).
- Decision: Maven with the Maven Wrapper (`mvnw`), so no separate installation is needed.
- Consequences: simple and well known, and Spring Boot picks compatible library versions for us. Gradle would be more flexible, but we do not need that.

## Database for development: PostgreSQL 18 in Docker Compose

The domain needs PostgreSQL features (for example, preventing overlapping rentals), and setup must be reproducible on any machine.

- Options: PostgreSQL installed on the machine; PostgreSQL in a container; an embedded database (H2).
- Decision: PostgreSQL 18 (`postgres:18`) started by `docker-compose.yml` in the repository root.
  - The port is published on `127.0.0.1` only.
  - Data lives in a named volume mounted at `/var/lib/postgresql`. Since PostgreSQL 18 the image stores data in a version-specific directory below that path, so mounting `/var/lib/postgresql/data` as older guides show would not persist data.
  - Database name, user and password come from a local `.env` file that is not committed; `.env.example` documents the names.
- Consequences: one command starts the database, and it is the same engine we will use in production, which is why H2 was rejected. Docker is required.

## Secrets and connection settings: environment variables

The repository is public, so passwords and, later, payment and AI provider keys must never be committed.

- Options: values in `application.properties`; a profile-specific file excluded from git; environment variables.
- Decision: environment variables, using Spring Boot's relaxed binding (`SPRING_DATASOURCE_URL` is read as `spring.datasource.url`). Nothing secret is written into `application.properties`. Locally the variables are set in the IDE run configuration.
- Consequences: the same approach works locally, in Docker and in CI. Anyone new has to set the variables first; `.env.example` shows which.
