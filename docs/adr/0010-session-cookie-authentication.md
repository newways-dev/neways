# 0010. Session cookie authentication

- Status: accepted
- Date: 2026-12-06

## Context

Users need to log in, and the backend must recognise them on later requests. The shop has one backend and one Next.js frontend. Browsing, the cart and guest checkout work without an account. Rentals and the rest need one.

## Options considered

- **Server-side session in an HttpOnly cookie.** The cookie holds only a session number. This is what Spring Security does by default.
- **JWT.** A signed token with the user's data inside. It fits when login lives on a separate server or when several services share it. A stolen token works until it expires.

## Decision

Session in an HttpOnly cookie, with Spring Security's CSRF protection turned on. The catalog stays public.

The frontend calls the API through a Next.js rewrite (`/api/*` goes to the backend), so the browser sees one address. Cookies then work without extra CORS setup.

## Consequences

- A session can be ended on the server at any time, so a lost login is easy to cancel.
- The frontend must send the CSRF token with changing requests, and pass the user's cookie along when Next.js calls the backend on the server.

## References

- [Spring Security: session management](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/session-management.html)
- [Spring Security: OAuth 2.0 resource server](https://docs.spring.io/spring-security/reference/7.1/servlet/oauth2/resource-server/index.html)
- [Next.js: rewrites](https://nextjs.org/docs/app/api-reference/config/next-config-js/rewrites)
