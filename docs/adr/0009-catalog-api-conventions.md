# 0009. Catalog API conventions

- Status: accepted
- Date: 2026-12-06

Three small rules from the first catalog endpoints. They apply to the rest of the API too.

## Return DTO records, not entities

An entity is shaped by the database and has lazy relations. Returning it would leak table details and could fire queries while the JSON is written. A record contains exactly what the client should get, so tables can change without breaking the API.

## Load the product list in separate queries

A list page needs products, their variants and their prices. Loading variants one product at a time means one extra query per product (the N+1 problem). One big join repeats each product once per variant, and the database would then paginate those repeated rows instead of products.

We use separate queries instead: the page of products (plus a count), then all their variants, then all their prices. The number of queries stays the same however many products are on the page, and the page size stays correct. We checked the SQL log.

Pages are 20 items by default, sorted by name, at most 100. The response is our own `PageResponse`, so the JSON does not depend on Spring's internal page class.

## Report errors as ProblemDetail

An unknown id returns a 404 in the standard RFC 9457 format. A service throws a small exception, and one `@RestControllerAdvice` turns it into the response, so services know nothing about HTTP and all errors look alike.

## Consequences

- Every endpoint needs a response record and some mapping code. More typing, but easy to test.
- With separate queries, the code groups the results by id by hand.
- Each new kind of error needs its own exception and handler method.

## References

- [RFC 9457: Problem Details for HTTP APIs](https://www.rfc-editor.org/rfc/rfc9457)
- [Spring Framework: error responses](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html)
