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
- [x] Local PostgreSQL 17 + pgvector Docker Compose service added.
- [x] Database initialization script enables the pgvector extension.

## Runtime verification
- [ ] Maven build executed successfully.
- [ ] Automated tests executed successfully.
- [ ] Spring application startup verified.
- [ ] Live OpenAI provider call verified.
- [ ] Docker Compose database startup verified.
- [ ] pgvector extension verified in a running database.

The GitHub Actions run for the initial backend commit was observed starting and entering the Maven test step, but it had not completed at the time of this update. No build/test result is claimed yet. Authored tests are not the same as passing tests.

## Remaining
- [ ] Review CI result and fix any compile/test failures.
- [ ] Add Maven Wrapper.
- [ ] Connect backend persistence to PostgreSQL and add migrations.
- [ ] Add document upload and ingestion.
- [ ] Add embeddings, vector retrieval, and source citations.
- [ ] Add identity and permission-aware retrieval.
- [ ] Add controlled tool calling and confirmation.
- [ ] Add conversation persistence and React UI.
- [ ] Add evaluation, operational safeguards, and deployment guide.

## Current milestone
Milestone 1 — Initial LLM chat slice and local vector database infrastructure are authored. Runtime behavior is not yet verified.
