# 0006. UUIDv7 primary keys

- Status: accepted
- Date: 2026-12-06

## Context

Identifiers of orders, bookings and tours appear in URLs and emails. Sequential numbers can be guessed and reveal volumes. Random UUIDs (version 4) fragment indexes on growing tables.

## Options considered

1. `BIGINT` with `GENERATED ALWAYS AS IDENTITY`.
2. UUID version 7, generated with the built-in `uuidv7()` function of PostgreSQL 18.
3. Hybrid: internal `BIGINT` key plus a separate public UUIDv7 column.

## Decision

UUIDv7 as the primary key of all tables, with the database default `uuidv7()`. One rule for the whole project; there is no second identifier to maintain.

UUIDv7 values are ordered by creation time, so inserts stay close together in the index, unlike random UUIDs.

## Consequences

- Ids in URLs cannot be guessed, and inserts stay efficient.
- Keys are twice the size of `BIGINT` and harder to read when debugging. At our size that does not matter.
- Needs PostgreSQL 18 or later (see ADR 0001).

## References

- [PostgreSQL 18: UUID functions](https://www.postgresql.org/docs/18/functions-uuid.html)
- [Encore: UUID vs bigint primary keys](https://encore.dev/articles/uuid-vs-bigint-primary-keys)
- [credativ: UUIDv4 vs UUIDv7 in PostgreSQL 18](https://www.credativ.de/en/blog/postgresql-en/a-deeper-look-at-old-uuidv4-vs-new-uuidv7-in-postgresql-18/)
