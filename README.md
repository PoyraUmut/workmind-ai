# WorkMind AI

Enterprise knowledge and workflow assistant demonstrating practical LLM application development with Java and Spring AI.

Employees ask questions about approved company documents. The system retrieves relevant passages, generates grounded answers, and cites actual sources. It also demonstrates a read-only document inventory tool and a leave-request draft workflow that requires explicit user confirmation.

## Planned capabilities
- LLM chat with configurable prompts and safe error handling
- PDF ingestion, page-aware chunking, OpenAI embeddings, and PostgreSQL/pgvector indexing
- Organization-aware retrieval and grounded answers with source citations
- Read-only document inventory and confirmation-gated leave request preparation
- Conversation history, controlled tools, evaluation, and deployment safeguards

Only features marked implemented in [project status](docs/PROJECT_STATUS.md) are implemented. Automated CI verification and local runtime verification are reported separately.

## Stack
Java 21, Spring Boot 3.5.6, Spring AI 1.1.8, PostgreSQL 17 + pgvector, React, Docker Compose, Nginx, JUnit 5, and Testcontainers.

## Documentation
- [Status](docs/PROJECT_STATUS.md) · [Roadmap](docs/ROADMAP.md) · [Architecture](docs/ARCHITECTURE.md)
- [AI design](docs/AI_DESIGN.md) · [Evaluation](docs/EVALUATION.md) · [Development rules](docs/DEVELOPMENT_GUIDELINES.md)
- [Setup](docs/SETUP.md) · [API documentation](docs/API.md) · [Decisions](docs/DECISIONS.md) · [Agent handoff](docs/HANDOFF.md)

## Current implementation state

The repository now contains organization-authenticated PDF ingestion and cited RAG chat, a React workspace UI, persistent conversation history, a read-only Spring AI document inventory tool, and a confirmation-gated leave request workflow. The model can prepare a draft, but only the signed-in user can confirm submission. Conversation messages and their citations are stored in PostgreSQL; users can list and restore only their own conversations, and a bounded history window supports follow-up questions without treating prior assistant text as factual evidence. Backend CI run 93 passed all 16 tests (0 failures, 0 skips) on commit `42d6d09abd1974a0a62224ce6615ff28f1344885`, including organization-filtered retrieval request construction, citation metadata mapping, PDF extraction-to-index handoff, PostgreSQL 17 Testcontainers coverage for Flyway V1–V6, conversation history, and confirmation-safe leave requests. The official Maven Wrapper 3.3.4, pinned to Maven 3.9.16, was generated and executed successfully in GitHub Actions (16/16 tests). Normal Backend CI now uses the wrapper; run 52616898520 passed 18 tests with 0 failures and 1 intentionally skipped opt-in live evaluation. A deterministic pgvector integration test now exercises real vector storage/retrieval and organization isolation without API credentials. Container CI run 52615989732 passed the full Compose startup and HTTP smoke test. The latest Container CI run 20 also passed on the commit containing the deterministic pgvector integration test. A synthetic policy corpus and an opt-in, cost-limited live RAG evaluation test are included; real-provider evaluation has not yet been run. Aggregate chat-completion request, latency, and token metrics are available through authenticated Actuator endpoints (in-memory and reset on restart). Generated chat output defaults to a configurable 800-token cap. Backend CI run 108 and Container CI run 26 passed on the output-token configuration commit. The Maven distribution checksum was verified in Backend CI run 109 and Container CI run 27 passed on that same commit. Frontend CI run 14 passed the TypeScript check and Vite production build on commit `6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7`. Backend and frontend Dockerfiles plus a full-stack Compose definition are present. Container CI run 9 successfully validated Compose configuration, built both images, started PostgreSQL/backend/frontend, and passed backend health plus frontend response checks. Local Compose startup, live OpenAI calls, and full browser upload-to-answer/confirmation behavior still require manual verification. OpenAPI/Swagger UI support has been added; Backend CI run 92 passed all 14 tests and Container CI run 11 passed the full Compose smoke test. The latest API documentation toggle change passed Backend CI and Container CI. The regular Backend CI now uses the committed Maven Wrapper and passed 17 tests with one intentionally skipped live evaluation. See [project status](docs/PROJECT_STATUS.md) for the exact verification record.

## Security
Never commit API keys, passwords, access tokens, private documents, or production data. Retrieved documents and model output are untrusted. The model is never an authorization boundary.
