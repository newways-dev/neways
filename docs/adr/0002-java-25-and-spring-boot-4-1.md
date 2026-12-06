# 0002. Java 25 and Spring Boot 4.1.x

- Status: accepted
- Date: 2026-12-06

## Context

The project targets a long-term supported Java. Spring Boot 4.1.3 and 4.2.0 were both available. The planned AI assistant uses Spring AI, whose compatibility with Spring Boot is version specific.

## Options considered

1. Java 25 (LTS) with Spring Boot 4.1.3.
2. Java 25 with Spring Boot 4.2.0.
3. Java 26 or 27 (not LTS).

## Decision

Java 25 and Spring Boot 4.1.3.

Spring AI 2.0.x documents support for Spring Boot 4.0.x and 4.1.x. Spring AI 2.1, which requires Spring Boot 4.2, had not reached a stable release when this decision was made. Staying on 4.1.x keeps every planned dependency on a documented combination.

## Consequences

- Everything runs on JDK 25, in the IDE and in CI.
- We plan to move to Spring Boot 4.2 once Spring AI 2.1 is stable. That will be a new record.

## References

- [Spring Boot 4.1 system requirements](https://docs.spring.io/spring-boot/4.1/system-requirements.html)
- [Spring AI 2.0 getting started](https://docs.spring.io/spring-ai/reference/2.0/getting-started.html)
