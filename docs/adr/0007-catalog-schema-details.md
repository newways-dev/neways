# 0007. Catalog schema details

- Status: accepted
- Date: 2026-12-06

Smaller schema decisions made while writing the first migration (`0001-catalog-schema.sql`). They refine ADR 0004 (catalog model), 0005 (prices) and 0006 (UUIDv7 keys).

## Categories form a tree with a parent column

A category can have a parent, so the menu can nest ("Camping → Tents").

- Options: a flat list; a tree stored as a parent column (adjacency list) read with a recursive query; a materialized path (`ltree`); a closure table.
- Decision: adjacency list, one `parent_id` column pointing to the same table. The catalogue has a few dozen categories, a shallow tree and rare changes, so a recursive query is fast enough and the simplest to maintain. If the tree ever grows large, we can move to `ltree`.
- `slug` is unique across the whole table, which keeps URLs like `/categories/tents` unambiguous.
- Cycles: the database blocks a category being its own parent. Longer cycles are checked in code when a category is moved, and recursive queries use PostgreSQL's `CYCLE` clause so bad data cannot make them loop forever.

## One table for locations

A location is a physical place that holds stock and hands out rentals, for example Hamburg or Denver. We do not split warehouses from pickup points because nothing in the project needs the difference. It stores a country code and an IANA time zone name such as `Europe/Berlin`, never a numeric offset, because offsets change with daylight saving time.

## Exceptions to "UUIDv7 everywhere"

- `currency` uses the ISO 4217 code (`EUR`) as its key. It is short, stable and readable in other tables.
- `variant_price` (variant + currency) and `stock` (variant + location) use a composite key of the two things they link. A separate id would add nothing.

## Audit columns

Every table except `currency` has `created_at` and `updated_at` as `TIMESTAMPTZ`. The database fills `created_at`; the application updates `updated_at` through Spring Data auditing. A database trigger would also catch manual SQL edits, but it hides logic in the database. We can add one later.

## Consequences

- Foreign keys do not cascade, so a category with products or a product with variants cannot be deleted by accident.
- An applied migration is never edited. Schema fixes are new migrations.

## References

- [Hierarchical data in PostgreSQL (overview)](https://dev.to/dowerdev/implementing-hierarchical-data-structures-in-postgresql-ltree-vs-adjacency-list-vs-closure-table-2jpb)
- [Category tree with a recursive CTE](https://www.vincentschmalbach.com/how-to-query-a-category-tree-in-postgresql-with-a-recursive-cte/)
- [IANA vs offset-based time zones](https://dev.to/kulikboxx/iana-vs-offset-based-time-zones-what-every-developer-should-know-53ih)
