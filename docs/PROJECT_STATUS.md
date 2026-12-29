# Project Status

Last updated: 2026-12-30

## Verified repository implementation

- [x] Java 21 / Spring Boot 3.5.6 / Spring AI 1.1.8 modular-monolith backend.
- [x] Organization registration/login, BCrypt password hashing, HS256 JWT authentication, and role-based document upload authorization.
- [x] PDF upload validation, page-aware PDF extraction, chunking, PostgreSQL persistence, OpenAI embeddings, and pgvector indexing.
- [x] Organization-scoped retrieval with source citations.
- [x] Persistent conversations, messages, citations, bounded follow-up context, and user/organization ownership checks.
- [x] Read-only AI document inventory tool scoped to the verified organization.
- [x] Confirmation-gated leave request draft tool. Drafts expire after 10 minutes; explicit user confirmation is required; confirmation is ownership-checked, transactional, and idempotent.
- [x] React + TypeScript UI for authentication, PDF upload, cited chat, conversation history, and pending leave confirmation.
- [x] PostgreSQL 17 + pgvector, Flyway migrations V1–V6, Testcontainers integration tests, and Docker Compose.
- [x] Backend CI run 90 passed all 14 tests (0 failures, 0 skips) on commit `954b70886b33601039f2322a9c8f7fdc305cf660`.
- [x] Frontend CI run 14 passed TypeScript checks and the Vite production build on commit `6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7`.
- [x] Container CI run 9 passed Compose validation, image builds, full-stack startup, backend health, and frontend HTTP smoke checks on commit `954b70886b33601039f2322a9c8f7fdc305cf660`.
- [x] RAG evaluation starter cases and evaluation rubric documented. These are fixtures, not measured live-model results.
- [x] OpenAPI/Swagger UI dependency 2.10.3 added for Spring Boot 3.5 compatibility; documentation routes are permitted by the stateless security filter chain. Backend CI run 92 passed all 14 tests (0 failures, 0 skips); Container CI run 11 passed full Compose startup and HTTP smoke checks on commit `39af051803adfd5cf6517659ffe05bffe855e5d9`.
- [x] Document ingestion unit tests now exercise PDFBox page-aware extraction, chunk persistence handoff, and embedding-index handoff with controlled dependencies. Backend CI run 93 passed all 16 tests (0 failures, 0 skips) on commit `42d6d09abd1974a0a62224ce6615ff28f1344885`.
- [x] Deterministic PostgreSQL/pgvector integration test covers PDF ingestion, vector persistence, similarity retrieval, and organization isolation using a local deterministic test embedding model (no API key). Backend CI run 102 passed 18 tests with 0 failures and 1 intentionally skipped live evaluation on commit `4a58cee0b6b6dd1c82cd145514566d84d42ffdaa`.
- [x] Aggregate chat observability records model request counts, latency, and prompt/completion/total token counts when returned by the provider. Metrics are process-local, reset on restart, exclude embeddings, contain no prompt/document content, and are exposed through authenticated Actuator endpoints. Backend CI run 106 passed 20 tests with 0 failures and 1 intentionally skipped live evaluation; Container CI run 24 passed full Compose startup and HTTP smoke checks on commit `41bf00df03e6a70a0b27fd9ad773f8f830a52baa`.
- [x] Container CI run 20 passed Compose validation, backend/frontend image builds, full-stack startup, backend health, and frontend HTTP smoke checks on the same commit [4a58cee](https://github.com/PoyraUmut/workmind-ai/commit/4a58cee0b6b6dd1c82cd145514566d84d42ffdaa).
- [x] Official Apache Maven Wrapper Plugin 3.3.4 generated `backend/mvnw`, `backend/mvnw.cmd`, and wrapper properties pinned to Maven 3.9.16 with a SHA-256 distribution checksum. Backend CI run 109 successfully downloaded and verified the distribution before running the test suite; Container CI run 27 passed full Compose startup on the same commit. The wrapper itself ran the backend suite successfully: 16 tests, 0 failures, 0 skips, in GitHub Actions run [52615519475](https://github.com/PoyraUmut/workmind-ai/actions/runs/52615519475). Regular Backend CI uses the wrapper; run [52615989415](https://github.com/PoyraUmut/workmind-ai/actions/runs/52615989415) passed 17 tests with 0 failures and 1 intentionally skipped live evaluation.

## Runtime verification still required

- [ ] User-local Docker Compose and Spring Boot startup.
- [ ] Live OpenAI chat and embedding calls.
- [ ] Browser verification of PDF upload → indexing → cited answer.
- [ ] Browser verification of leave draft → explicit confirmation → submitted request.
- [ ] Verify Swagger UI and generated OpenAPI schema against the user's local running application.

CI validates automated tests and container startup in GitHub Actions. It does not prove live provider calls or the user's local/browser workflow.

## Remaining work

- [x] Switch the regular Backend CI workflow to the committed Maven Wrapper. The first wrapper-based Backend CI run [52615843315](https://github.com/PoyraUmut/workmind-ai/actions/runs/52615843315) passed 16/16 tests. Backend CI run [52616898520](https://github.com/PoyraUmut/workmind-ai/actions/runs/52616898520) passed 18 tests with 0 failures, 0 errors, and 1 intentionally skipped live evaluation after adding real pgvector integration coverage.
- [x] Add a synthetic fictional policy corpus and an opt-in live RAG evaluation test with a two-question cap, 300-token chat output limit, and no real customer data. It is skipped in normal CI unless `WORKMIND_LIVE_EVAL=true`; live provider execution remains unverified.
- [ ] Run the opt-in live RAG evaluation locally with Docker and a private API key; record the actual result and provider usage without storing secrets.
- [ ] Complete user-local Docker Compose and browser verification when PC access is available.
- [ ] Production hosting hardening (managed object storage, TLS/reverse proxy, backups, monitoring, production secrets/identity) is deferred until an actual public deployment is planned.
- [ ] Manager approval/rejection and document-level ACLs are intentionally out of scope for this focused AI portfolio; the demo illustrates explicit user confirmation and organization-wide document visibility.

## Current milestone

Core portfolio vertical slices are implemented: authenticated document RAG, persistent cited conversations, a read-only AI tool, and a confirmation-gated business workflow. Swagger/OpenAPI support and the API documentation disable switch passed Backend CI and Container CI. The official Maven Wrapper 3.3.4 is committed and used by regular CI. Backend CI run 106 passed 20 tests with one intentionally skipped opt-in live evaluation. Deterministic pgvector integration verifies PDF ingestion, vector storage/retrieval, and tenant filtering without API credentials. Aggregate token and latency metrics are implemented; the separate live RAG evaluation remains unrun against a real provider.
