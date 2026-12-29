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
- [x] Bounded overlapping chunking and chunk unit tests authored.
- [x] Document metadata and page-aware chunks persisted in PostgreSQL.
- [x] Local filesystem document storage adapter added; upload disabled by default until authorization exists.

## Runtime verification still needed
- [ ] Spring application startup verified.
- [ ] Live OpenAI provider call verified.
- [ ] Docker Compose database startup verified.
- [ ] pgvector extension verified in a running database.
- [ ] Chat endpoint manually verified against a running application.

The GitHub Actions result proves the backend compiled and the authored controller tests passed for the recorded commit. It does not prove local Docker startup, live provider connectivity, or end-to-end application behavior.

## Remaining
- [ ] Add Maven Wrapper.
- [ ] Verify PostgreSQL/Flyway startup and PDF upload end-to-end in a local environment.
- [ ] Add finer document-level visibility/ACL rules beyond organization-wide knowledge access.
- [ ] Add integration tests for PostgreSQL migrations, pgvector filters, and PDF-to-embedding ingestion.
- [ ] Add auth hardening needed for production (email verification, password reset, rate limiting, refresh-token lifecycle).
- [ ] Add controlled tool calling and confirmation.
- [ ] Add conversation persistence and React UI.
- [ ] Add evaluation, operational safeguards, and deployment guide.

## Current milestone
Milestone 2 — PDF ingestion slice authored: upload validation, page-aware extraction, chunking, relational persistence, and local storage. GitHub Actions run 13 passed for the backend changes on commit `1283f7bc3026a876d63f9600e25be527fa5e596b` (6 tests, 0 failures). Local PostgreSQL/Flyway/upload runtime verification remains outstanding; upload is disabled by default pending authorization.
