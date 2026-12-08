# 0012. Guest cart

- Status: accepted
- Date: 2026-12-08

## Context

People can fill a cart without an account.

## Decision

The cart is stored in the database. The visitor keeps a random code in a cookie, so the cart is still there after closing the browser or restarting the server.

We did not keep it in the HTTP session (it expires) or only in the browser (the server could not check it).

## Consequences

- Old carts need a cleanup one day.
- Stock check and merging with an account's cart come later.
