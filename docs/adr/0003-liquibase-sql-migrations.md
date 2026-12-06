# 0003. Liquibase with SQL changesets and a YAML master file

- Status: accepted
- Date: 2026-12-06

## Context

The database schema must be versioned and reproducible. Hibernate's automatic schema generation is not suitable for a schema that evolves in production. The domain needs PostgreSQL features (for example, exclusion constraints on date ranges) that database-neutral formats cannot express.

## Options considered

1. Hibernate schema generation.
2. Flyway.
3. Liquibase with database-neutral changesets (YAML, XML, JSON).
4. Liquibase with SQL changesets, included from a YAML master file.

## Decision

Option 4.

- The master file is `db/changelog/db.changelog-master.yaml`, the path Spring Boot expects by default.
- It lists each changelog file explicitly with `include`, so the order of migrations is visible in one place.
- The changes themselves are SQL files that start with `--liquibase formatted sql`, one `--changeset author:id` header per change.
- An applied changeset is never edited. Fixes are new changesets.

Liquibase documentation recommends a YAML, XML or JSON master file when SQL files are used, because including files from inside a formatted SQL changelog is not supported in all versions.

## Consequences

- We write real PostgreSQL SQL and see exactly what runs.
- The migrations only work on PostgreSQL, which is fine because we do not plan to switch.

## References

- [Liquibase SQL format](https://docs.liquibase.com/concepts/sql-format.html)
- [Liquibase includeAll](https://docs.liquibase.com/concepts/includeall.html)
