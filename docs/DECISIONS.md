# Decision Log

## 2026-12-29 — Modular monolith
One Spring Boot deployable with internal module boundaries. This fits the bounded portfolio scope and avoids unnecessary distributed complexity.

## 2026-12-29 — PostgreSQL + pgvector
Use one database for relational application data and vector similarity search rather than adding a separate vector service.

## 2026-12-29 — Java 21 and Spring AI
Use Java 21, Spring Boot 3.x, and a compatible Spring AI 1.x release to demonstrate Java backend and practical LLM integration. Verify and pin exact versions before implementation.

## 2026-12-29 — RAG before agent autonomy
Deliver grounded document Q&A, citations, and permission boundaries before broad tool calling. Tools remain narrow, allow-listed, and application-authorized.

## 2026-12-29 — No microservices
Do not introduce microservices without a demonstrated requirement.
