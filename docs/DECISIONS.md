# Decision Log

## 2026-12-29 — Modular monolith
One Spring Boot deployable with internal module boundaries. This fits the bounded portfolio scope and avoids unnecessary distributed complexity.

## 2026-12-29 — PostgreSQL + pgvector
Use one database for relational application data and vector similarity search rather than adding a separate vector service.

## 2026-12-29 — Java 21, Spring Boot 3.5.6, Spring AI 1.1.8
Use Java 21, Spring Boot 3.5.6, and Spring AI 1.1.8. Spring AI 1.1 documentation explicitly supports Spring Boot 3.4.x and 3.5.x. Spring AI 2.1.x belongs to the Spring Boot 4.2 generation, so it is not mixed into this Boot 3 application. Revisit only as a deliberate coordinated upgrade.

References:
- [Spring AI 1.1 Getting Started](https://docs.spring.io/spring-ai/reference/1.1/getting-started.html)
- [Spring AI 2.1 Project Setup](https://docs.spring.io/spring-ai/reference/2.1/get-started/project-setup.html)

## 2026-12-29 — RAG before agent autonomy
Deliver grounded document Q&A, citations, and permission boundaries before broad tool calling. Tools remain narrow, allow-listed, and application-authorized.

## 2026-12-29 — No microservices
Do not introduce microservices without a demonstrated requirement.

## 2026-12-29 — First chat provider
Use Spring AI's OpenAI starter behind ChatClient. Provider credentials are injected through `OPENAI_API_KEY`; no secret is committed.

## 2026-12-29 — Initial organization authentication
Use self-service organization registration with one initial Owner, BCrypt password hashes, and short-lived HS256 JWTs. Derive organization scope only from a verified token claim. This is sufficient for the portfolio MVP; email verification, refresh tokens, password reset, rate limiting, and external identity providers remain out of scope until needed.
