# Project Status

Last updated: 2026-12-29

## Repository work completed
- [x] GitHub repository reachable; default branch is main.
- [x] Product and engineering documentation initialized.
- [x] Backend Maven project scaffold created.
- [x] Spring Boot application entry point and configuration added.
- [x] Initial `POST /api/v1/chat` request/response/controller/service added.
- [x] Request validation and consistent API error response added.
- [x] Controller tests authored for valid, blank, and oversized messages.
- [x] Java 21 GitHub Actions backend test workflow added.
- [x] Backend Maven build and controller tests passed in GitHub Actions on commit `5b19d2440c2dd2005af4566e03fd2ff51cda4ca1`.
- [x] PDF ingestion and chunker tests passed in GitHub Actions run 13 on commit `1283f7bc3026a876d63f9600e25be527fa5e596b` (6 tests total, 0 failures).
- [x] Local PostgreSQL 17 + pgvector Docker Compose service added.
- [x] Database initialization script enables the pgvector extension.
- [x] PostgreSQL JDBC persistence and Flyway migration support added.
- [x] PDF upload validation and page-aware PDFBox text extraction authored.
- [x] OpenAI `text-embedding-3-small` embedding configuration and Spring AI PgVectorStore added.
- [x] Uploaded chunks are indexed in pgvector with document, filename, page, and chunk metadata.
- [x] Internal organization-scoped vector search returns source text and original page metadata.
- [x] Organization registration and login endpoints added with BCrypt password hashes.
- [x] Short-lived HS256 JWT authentication and stateless Spring Security configured.
- [x] Document upload restricted to Owner/Admin and associated with organization/uploader IDs.
- [x] Chat retrieval scoped by verified JWT organization claim and returns source citations.
- [x] Unauthenticated chat requests rejected by Spring Security tests.
- [x] GitHub Actions run 24 passed on commit `d16ba515a36c2e3fd9c2250a8474a751e43c2dfa` after correcting the Spring AI YAML configuration (6 tests, 0 failures).
- [x] GitHub Actions run 48 passed on commit `086c48516acb265ef6ac6c4b7a28a90985b6925a` (7 tests, 0 failures), including the authenticated chat controller and latest RAG citation/query-limit changes.
- [x] PostgreSQL Testcontainers integration tests verify Flyway migrations, pgvector schema/extension initialization, and organization-owned document/chunk persistence.
- [x] Testcontainers upgraded to 1.21.4 for Docker Engine API compatibility; GitHub Actions run 52 passed all 9 tests with 0 failures and 0 skips on commit `773ffa903964ab20b06c40e599aa5acdc9ddcaf0`.
- [x] Spring Boot loads the local `.env` file as optional properties; local uploaded files under `data/` are Git-ignored.
- [x] React + TypeScript workspace UI added for registration/login, PDF upload, cited chat, and sign-out.
- [x] Vite development proxy routes `/api` to the Spring Boot backend.
- [x] Frontend production build passed GitHub Actions Frontend CI run 3 on commit `a5c4bd1332ab6121ab4c98ebdca81976d9a8e2a7`.
- [x] Bounded overlapping chunking and chunk unit tests authored.
- [x] Document metadata and page-aware chunks persisted in PostgreSQL.
- [x] Local filesystem document storage adapter added; uploaded files under `data/` are ignored by Git.
- [x] API error handling preserves expected HTTP status codes for request validation and conflicts.
- [x] Flyway V4 adds persistent conversations, ordered messages, and normalized source citations.
- [x] Chat requests create or continue conversations; every user and assistant turn is persisted.
- [x] Conversation history API lists the signed-in user's conversations and returns messages with their saved citations.
- [x] Conversation ownership is enforced by both organization and user ID; another user receives not-found for a conversation they do not own.
- [x] Bounded prior conversation context (last 10 messages, max 8,000 characters) is used for reference resolution and retrieval; retrieved documents remain the only evidence for company facts.
- [x] PostgreSQL integration coverage verifies conversation/message/citation persistence and user isolation. Backend CI run 67 passed all 11 tests (0 failures, 0 skips) on commit `5d411a990516a1ac86a62de503ca74f691986109`.
- [x] React UI supports creating new chats, listing recent conversations, switching conversations, and restoring persisted messages/citations after sign-in.
- [x] Frontend CI run 8 passed the TypeScript check and Vite production build on commit `e0d687b3a15de90aeb6713ec2e8570459ee3fb55`.
- [x] Added a Spring AI `@Tool` read-only `listIndexedCompanyDocuments` capability, scoped to the verified organization ID and exposed only per chat request.
- [x] Document inventory tool returns indexed document metadata only; it cannot read arbitrary tenant IDs or modify data.
- [x] Backend CI run 72 passed all 11 tests (0 failures, 0 skips) on commit `89d6959d50a02d97818ef75ac0880370e846e0c4`, including the organization-scoped document inventory query.
- [x] Spring AI exposes `prepareLeaveRequest` as a per-request tool; it creates a 10-minute draft only and cannot submit a leave request.
- [x] Authenticated pending-leave APIs list, confirm, and cancel the signed-in user's own drafts.
- [x] Confirmation verifies organization and user ownership, locks the pending row, creates the leave request transactionally, and is idempotent for repeated confirmation.
- [x] Leave date/reason validation and confirmation-only submission are covered by PostgreSQL Testcontainers integration tests.
- [x] Backend CI run 82 passed all 12 tests (0 failures, 0 skips) on commit `cf9e386e02abfc042923f529afb3b470d290af67`.
- [x] Repeated preparation of the same leave draft in the same conversation reuses the existing unexpired pending draft; a PostgreSQL partial unique index makes this concurrency-safe.
- [x] Flyway V6 adds a partial unique index preventing duplicate active leave drafts. Backend CI run 88 passed all 12 tests on commit `b66384967e4734627e13d24364c9c428d14d728a`.
- [x] DOCUMENT_UPLOAD_ENABLED is now explicitly mapped to the Spring property that controls document uploads.
- [x] Multi-stage backend and frontend Dockerfiles added; Nginx serves the React build and proxies API requests to Spring Boot.
- [x] Docker Compose now defines PostgreSQL, backend, and frontend services with database health dependency and persistent database/document storage.
- [x] Container CI run 3 successfully validated Compose configuration and built both backend and frontend images on commit `e3e7f74cd8b96db6aba2cfc2679844a96f939440`.
- [x] Container CI run 7 passed on commit `df63082d5c28049610ae5669fe698ccabf989221`: validated Compose, built both images, started PostgreSQL/backend/frontend, verified `/actuator/health` and the frontend HTML response, and cleaned up.
- [x] Container CI run 9 repeated the complete Compose smoke test successfully on commit `954b70886b33601039f2322a9c8f7fdc305cf660` with Flyway V6 and the RAG evaluation fixture present.
- [x] KnowledgeSearchService unit tests verify organization metadata filtering, result-limit clamping, similarity threshold, and filename/page metadata mapping.
- [x] Added a representative RAG evaluation fixture and docs covering grounded answers, abstention, prompt injection, follow-up context, and tenant isolation.
- [x] Backend CI run 89 passed all 14 tests (0 failures, 0 skips) on commit `c03dbe00cdd84ee20da03bf888206dc854b817cd`.
- [x] Backend CI run 90 also passed all 14 tests (0 failures, 0 skips) with the RAG evaluation fixture present on commit `954b70886b33601039f2322a9c8f7fdc305cf660`.
- [x] React UI displays pending leave drafts and requires an explicit Confirm click before submission; users can cancel drafts.
- [x] Frontend CI run 14 passed the TypeScript check and Vite production build on commit `6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7`.

## Runtime verification still needed
- [x] Flyway migrations, PostgreSQL tables, pgvector extension, and PgVectorStore schema verified in a PostgreSQL 17 Testcontainers environment in CI.
- [x] Full Docker Compose startup and backend/frontend smoke checks passed in GitHub Actions Container CI run 7.
- [ ] Docker Compose startup verified in the user's local environment.
- [ ] Spring application startup verified in the user's local environment.
- [ ] Live OpenAI chat and embedding calls verified.
- [ ] Full PDF upload → embedding → organization-scoped retrieval → cited chat manually verified from the browser.
- [ ] Frontend/backend browser flow manually verified locally.

Backend CI run 88 proves the backend compiled and all 12 tests passed with no failures or skips. Testcontainers exercised PostgreSQL 17, Flyway V1–V6, pgvector schema initialization, document persistence, conversation history, citations, user isolation, and the confirmation-gated leave workflow. CI does not prove the user's local Docker Compose workflow, live OpenAI embedding/chat/tool calls, or the full browser workflow.

## Remaining
- [ ] Add Maven Wrapper.
- [ ] Verify PostgreSQL/Flyway startup and PDF upload end-to-end in a local environment.
- [ ] Add finer document-level visibility/ACL rules beyond organization-wide knowledge access.
- [ ] Add a live/opt-in model evaluation runner for groundedness, citation correctness, abstention, and prompt-injection resilience; the current fixture is a review dataset, not an executed model benchmark.
- [ ] Add integration coverage for full PDF-to-embedding ingestion; current CI verifies persistence and organization-filtered retrieval construction.
- [ ] Add auth hardening needed for production (email verification, password reset, rate limiting, refresh-token lifecycle).


- [ ] Add evaluation, operational safeguards, and deployment guide.

## Current milestone
Milestone 10 — Read-only and confirmation-gated AI tools are implemented, and the application is containerized for local full-stack runs. Backend CI run 88 passed all 12 tests; Frontend CI run 14 passed the production build; Container CI run 3 built both images. Container CI run 7 successfully smoke-tested the complete Compose stack. Local Compose/app startup, live OpenAI tool-call behavior, and full browser confirmation flow remain outstanding.
