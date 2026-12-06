# 0011. Accounts, registration and login

- Status: accepted
- Date: 2026-12-06

Details of the account feature built on top of ADR 0010 (session cookie).

## Login uses Spring Security's built-in form login

`POST /api/auth/login` with the fields `email` and `password`. It answers with a plain status (200 or 401) instead of redirecting to a page, because the frontend only needs to know whether it worked. Logout is `POST /api/auth/logout`.

We considered our own login controller, but then the code has to save the login into the session by hand, and forgetting that is easy and silent. The built-in version does it for us.

## Registration

`POST /api/auth/register` creates an account and returns its id and email.

- The email is stored in lower case, and the database refuses two emails that differ only in case.
- The password must have 8 to 64 characters. We follow NIST and OWASP advice: length matters, so no rules like "one digit and one capital letter".
- Passwords are stored only as a hash, made by Spring's `DelegatingPasswordEncoder` (bcrypt today, and it can change later).
- Every new account gets the role `USER`.

## Roles live in tables

`role` lists the roles and `user_role` links a person to their roles, so one account can be a customer, a guide and later an admin, without a second account.

## Errors and CSRF

- Wrong input gives a 400 `ProblemDetail` that names the invalid fields. Error texts are always in English.
- CSRF protection uses Spring's SPA mode: the token travels in the `XSRF-TOKEN` cookie and comes back in the `X-XSRF-TOKEN` header.
- The internal error page `/error` must stay open, otherwise a 400 or 403 turns into a confusing 401. A test against a real server guards this.

## Consequences

- A new endpoint is closed by default. Opening it is an explicit line in `SecurityConfig`.
- The frontend has to send the CSRF header on every changing request, and send login data as a form, not JSON.
- Anyone can learn that an email is registered, because registration answers 409. Hiding this would need email confirmation, which we leave for later.

## References

- [Spring Security: password storage](https://docs.spring.io/spring-security/reference/7.1/features/authentication/password-storage.html)
- [Spring Security: CSRF](https://docs.spring.io/spring-security/reference/7.1/servlet/exploits/csrf.html)
- [Spring Security: form login](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/passwords/form.html)
- [NIST SP 800-63B: passwords](https://pages.nist.gov/800-63-4/sp800-63b/passwords)
