# 0005. Prices in a separate table, NUMERIC(12,2), currency reference table

- Status: accepted
- Date: 2026-12-06

## Context

The shop sells in EUR and USD. Retail prices are set by people per currency, not derived from an exchange rate. Money must never be stored in floating point.

## Options considered

Where prices live:
1. One column per currency in the variant table.
2. A separate `variant_price` table with one row per (variant, currency).
3. One base price converted by exchange rate.

Type of the amount:
1. `NUMERIC(12,2)` (Java `BigDecimal`).
2. `BIGINT` in minor units (cents).

How the currency is stored:
1. A `CHAR(3)` column with a `CHECK` list.
2. A `currency` reference table with a foreign key.

## Decision

- A `variant_price` table with a unique key on (variant, currency).
- Amounts as `NUMERIC(12,2)`.
- A `currency` reference table (ISO 4217 code, number of decimal places, name); prices reference it by foreign key.
- The PostgreSQL `money` type and floating point types are not used.

A period of validity (`valid_from`, `valid_to`) for promotions and price history is deliberately postponed and will be added by migration when needed.

Sources agree on the points above except the amount type: some recommend integer minor units, others `NUMERIC` with an explicit scale. Both are accepted practice. `NUMERIC(12,2)` was chosen for readability in SQL. Conversion to minor units happens at the payment provider boundary.

## Consequences

- Adding a currency is a data change, not a schema change.
- Orders will store the price paid at the time of purchase, separately from the catalogue.

## References

- [Prisma: modeling money](https://www.prisma.io/docs/orm/data-modeling/money)
- [Encore: storing money in Postgres](https://encore.dev/articles/store-money-in-postgres)
- [Crunchy Data: working with money in Postgres](https://www.crunchydata.com/blog/working-with-money-in-postgres)
