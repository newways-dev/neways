# Architecture Decision Records

This folder records the significant decisions made while building neways: what was decided, why, and what it costs.

## How to use this log

- One file per decision, named `NNNN-short-title.md`, numbered in order.
- Each record has: **Status**, **Context**, **Options considered**, **Decision**, **Consequences**.
- Statuses: `proposed`, `accepted`, `deprecated`, `superseded by ADR-NNNN`.
- An accepted record is not rewritten. If a decision changes, add a new record that supersedes the old one and link them both ways. Only the status line of the old record changes.
- Keep records short. Link to documentation for details.
- Routine choices with no real trade-off may share one record (see 0001). A decision that is likely to be replaced on its own gets its own record.
- Format: Michael Nygard's original ADR structure with an "Options considered" section borrowed from MADR.

## Index

| ADR | Title | Status |
|---|---|---|
| [0001](0001-project-setup.md) | Project setup and local environment | accepted |
| [0002](0002-java-25-and-spring-boot-4-1.md) | Java 25 and Spring Boot 4.1.x | accepted |
| [0003](0003-liquibase-sql-migrations.md) | Liquibase with SQL changesets and a YAML master file | accepted |
| [0004](0004-catalog-product-variant-stock.md) | Catalog model: product, variant, stock per location | accepted |
| [0005](0005-prices-and-currencies.md) | Prices in a separate table, NUMERIC(12,2), currency reference table | accepted |
| [0006](0006-uuidv7-primary-keys.md) | UUIDv7 primary keys | accepted |
| [0007](0007-catalog-schema-details.md) | Catalog schema details | accepted |
| [0008](0008-catalog-packages-by-feature.md) | Catalog code is split into packages by feature | accepted |
| [0009](0009-catalog-api-conventions.md) | Catalog API conventions: DTOs, separate queries, ProblemDetail | accepted |
| [0010](0010-session-cookie-authentication.md) | Session cookie authentication | accepted |
| [0011](0011-accounts-registration-and-login.md) | Accounts, registration and login | accepted |
| [0012](0012-guest-cart.md) | Guest cart | accepted |
