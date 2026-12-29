# Roadmap

## M0 — Foundation
Product scope, architecture, development rules, setup, decisions, status, and handoff docs. Then create backend/frontend scaffolds and local infrastructure.

## M1 — First LLM vertical slice
- Pin Spring Boot 3.x and compatible Spring AI 1.x versions after checking official compatibility.
- Add validated configuration, health endpoint, consistent API errors, and `POST /api/v1/chat`.
- Centralize prompts; bound input; handle provider failures safely; avoid secret-bearing logs.
- Add deterministic unit/integration tests.
- Acceptance: build/tests pass and a real provider call is verified. Do not claim live integration without a successful call.

## M2 — Document ingestion
Validate PDF type/size, extract page-aware text, chunk with metadata, persist documents/chunks, and handle failures/retries.

## M3 — RAG
Generate embeddings, store vectors in pgvector, retrieve with metadata and permission filters, assemble bounded context, and return citations mapped to real chunks/pages. Say when evidence is insufficient.

## M4 — Identity and access
Implement a focused user/organization model and enforce document access in backend queries. Test cross-user and cross-organization isolation.

## M5 — Controlled tools
Start with allow-listed read-only tools. Validate arguments and authorize every call in application code. Require explicit confirmation and idempotency for side effects. Audit minimal outcomes. The portfolio leave workflow stops at user-confirmed submission; manager approval is outside the demo scope.

## M6 — Reliability
Persist conversations, bound context and retention, add timeouts/rate limits/safe retries, cost/token tracking, prompt-injection defenses, and repeatable evaluation.

## M7 — Product delivery
React UI, responsive and accessible states, Docker Compose, OpenAPI, CI, deployment guide, screenshots, architecture explanation, and verified test results.

## Prioritization
Deliver complete vertical slices. Keep the first release focused on company-document Q&A and a small set of safe tools. Avoid unrelated HR/CRM modules, manager approval features, and speculative infrastructure.
