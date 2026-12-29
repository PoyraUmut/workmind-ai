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
- [x] Local PostgreSQL 17 + pgvector Docker Compose service added.
- [x] Database initialization script enables the pgvector extension.

## Runtime verification still needed
- [ ] Spring application startup verified.
- [ ] Live OpenAI provider call verified.
- [ ] Docker Compose database startup verified.
- [ ] pgvector extension verified in a running database.
- [ ] Chat endpoint manually verified against a running application.

The GitHub Actions result proves the backend compiled and the authored controller tests passed for the recorded commit. It does not prove local Docker startup, live provider connectivity, or end-to-end application behavior.

## Remaining
- [ ] Add Maven Wrapper.
- [ ] Connect backend persistence to PostgreSQL and add migrations.
- [ ] Add document upload and ingestion.
- [ ] Add embeddings, vector retrieval, and source citations.
- [ ] Add identity and permission-aware retrieval.
- [ ] Add controlled tool calling and confirmation.
- [ ] Add conversation persistence and React UI.
- [ ] Add evaluation, operational safeguards, and deployment guide.

## Current milestone
Milestone 1 — Initial LLM chat slice authored and backend build/tests verified in CI. Local runtime and live provider verification remain outstanding. PostgreSQL/pgvector infrastructure is authored but not yet run.
