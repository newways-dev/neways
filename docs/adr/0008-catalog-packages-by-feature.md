# 0008. Catalog code is split into packages by feature

- Status: accepted
- Date: 2026-12-06

## Context

The first catalog endpoints (categories, products, stock) put about thirty classes into one `catalog` folder. Finding anything meant scrolling past unrelated files, and nothing showed which part of the catalog used which.

## Options considered

- **By layer**: `controller/`, `service/`, `repository/`, `entity/` for the whole app. Familiar, but one change touches four folders, and every class has to be `public` so the layers can see each other.
- **One flat `catalog` package**: what we had. Fine for ten files, noisy at thirty.
- **By feature, sub-packages inside `catalog`**: `category/`, `product/`, `stock/`, each holding its own entity, repository, service, controller and response types.
- **Separate Maven modules** per feature. Strongest walls, but far too heavy for a solo project at this size.

## Decision

Sub-packages by feature inside `catalog`.

- `category/`: categories.
- `product/`: products, variants, prices and currencies. They are always read together, so they stay together.
- `stock/`: stock and locations. Stock depends on products, never the other way round.
- Shared pieces stay in `catalog`: `PageResponse` and the exception handler.

Classes are package-private by default. Only what a neighbouring package really needs is `public`: entities that others reference, `ProductRepository`, `ProductVariantRepository` and `ProductNotFoundException`. Controllers and services stay hidden.

The same split fits Spring Modulith if we adopt it later: it treats sub-packages as modules.

## Consequences

- A feature is one folder. Adding a new endpoint touches one place.
- `public` becomes a signal: if a class has it, another package uses it.
- Java does not stop `product` from importing `stock`. The direction is a rule we keep by hand until a tool such as Modulith checks it.
- The exception handler in `catalog` imports an exception from `product`, so the root and `product` know about each other. Small, but worth cleaning up if the handler grows.

## References

- [Spring Modulith: fundamentals (application modules)](https://docs.spring.io/spring-modulith/reference/fundamentals.html)
