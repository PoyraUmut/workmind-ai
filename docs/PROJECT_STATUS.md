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
- [x] Java 21 backend CI workflow added.

## Runtime verification
- [ ] Maven build executed successfully.
- [ ] Automated tests executed successfully.
- [ ] Spring application startup verified.
- [ ] Live OpenAI provider call verified.
- [ ] API behavior verified against a running application.

The repository changes above are present, but no build, test, startup, or live provider call has yet been executed in this environment. Authored tests are not the same as passing tests.

## Remaining
- [ ] Add Maven Wrapper and verify build/test workflow.
- [ ] Add PostgreSQL/pgvector Docker Compose environment.
- [ ] Add document upload and ingestion.
- [ ] Add embeddings, vector retrieval, and source citations.
- [ ] Add identity and permission-aware retrieval.
- [ ] Add controlled tool calling and confirmation.
- [ ] Add conversation persistence and React UI.
- [ ] Add evaluation, operational safeguards, and deployment guide.

## Current milestone
Milestone 1 — Initial LLM chat vertical slice has been authored, but is not yet runtime-verified. Local validation is still required.
