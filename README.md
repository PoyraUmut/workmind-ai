# WorkMind AI

Enterprise knowledge and workflow assistant demonstrating practical LLM application development with Java and Spring AI.

Employees ask questions about approved company documents. WorkMind retrieves relevant passages, generates grounded answers with source citations, and demonstrates safe business-tool execution through a confirmation-gated leave-request workflow.

## Core capabilities

- Spring AI chat with configurable model, bounded conversation context, and generated-output token cap.
- PDF ingestion with page-aware extraction, chunking, OpenAI embeddings, and PostgreSQL/pgvector storage.
- Organization-scoped retrieval and answers with document/page citations.
- Persistent conversations and user-scoped history.
- Read-only document inventory tool and explicit-confirmation leave-request tool.
- Aggregate chat request, latency, and provider-reported token metrics through authenticated Actuator endpoints.
- React + TypeScript frontend, Docker Compose, OpenAPI/Swagger UI, deterministic integration tests, and opt-in live RAG evaluation.

## Stack

Java 21, Spring Boot 3.5.6, Spring AI 1.1.8, PostgreSQL 17 + pgvector, React, TypeScript, Docker Compose, Nginx, JUnit 5, and Testcontainers.

## Documentation

- [Status](docs/PROJECT_STATUS.md) · [Roadmap](docs/ROADMAP.md) · [Architecture](docs/ARCHITECTURE.md)
- [AI design](docs/AI_DESIGN.md) · [Evaluation](docs/EVALUATION.md) · [Development rules](docs/DEVELOPMENT_GUIDELINES.md)
- [Setup](docs/SETUP.md) · [API documentation](docs/API.md) · [Decisions](docs/DECISIONS.md) · [Agent handoff](docs/HANDOFF.md)

## Verification

- Backend CI run [109](https://github.com/PoyraUmut/workmind-ai/actions/runs/52618270119): 20 tests, 0 failures, 0 errors, and 1 intentionally skipped live-provider evaluation. The run verifies the Maven 3.9.16 distribution checksum.
- Container CI run [27](https://github.com/PoyraUmut/workmind-ai/actions/runs/52618270126): Compose validation, both image builds, full-stack startup, backend health, and frontend HTTP response passed.
- Frontend CI run 14: TypeScript check and Vite production build passed.
- Deterministic pgvector integration tests verify PDF ingestion, vector persistence/retrieval, and organization filtering without paid API calls.
- The separate live RAG evaluation is opt-in and has not yet been run with a real OpenAI key. Local browser workflows also remain to be verified.

Only features marked implemented in [project status](docs/PROJECT_STATUS.md) are considered complete. CI verification, live-provider evaluation, and user-local runtime verification are reported separately.

## Security

Never commit API keys, passwords, access tokens, private documents, or production data. Retrieved documents and model output are untrusted. The model is never an authorization boundary. Production hosting still requires managed storage, TLS, backups, monitoring, and production-grade secrets/identity controls.
