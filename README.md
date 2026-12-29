# WorkMind AI

Enterprise knowledge and workflow assistant demonstrating practical LLM application development with Java and Spring AI.

Employees ask questions about approved company documents. The system retrieves relevant passages, generates grounded answers, and cites actual sources. A later workflow layer may invoke narrowly scoped business tools, with authorization and explicit confirmation handled by application code.

## Planned capabilities
- LLM chat with configurable prompts and safe error handling
- PDF ingestion, page-aware chunking, OpenAI embeddings, and PostgreSQL/pgvector indexing
- Organization-aware retrieval and grounded answers with source citations
- Controlled tool calling with validation, authorization, and confirmation
- Conversation history, controlled tools, evaluation, and deployment safeguards

Only features marked implemented in [project status](docs/PROJECT_STATUS.md) are implemented. Automated CI verification and local runtime verification are reported separately.

## Stack
Java 21, Spring Boot 3.5.6, Spring AI 1.1.8, PostgreSQL 17 + pgvector, React, Docker Compose, JUnit 5, and Testcontainers.

## Documentation
- [Status](docs/PROJECT_STATUS.md) · [Roadmap](docs/ROADMAP.md) · [Architecture](docs/ARCHITECTURE.md)
- [AI design](docs/AI_DESIGN.md) · [Development rules](docs/DEVELOPMENT_GUIDELINES.md)
- [Setup](docs/SETUP.md) · [Decisions](docs/DECISIONS.md) · [Agent handoff](docs/HANDOFF.md)

## Current implementation state

The backend chat endpoint and controller tests are implemented. A first PDF ingestion slice is also authored: validated upload, page-aware text extraction, overlapping chunks, PostgreSQL persistence, and local file storage. GitHub Actions run 13 passed all 6 backend tests (0 failures) on commit `1283f7bc3026a876d63f9600e25be527fa5e596b`. Upload remains disabled by default until authentication and document authorization are implemented. The backend Maven build and tests passed in [GitHub Actions run 1](https://github.com/PoyraUmut/workmind-ai/actions/runs/52581047011). This verifies compilation and the controller tests for that commit; it does not yet verify a live OpenAI request, local application startup, or Docker database startup. See [project status](docs/PROJECT_STATUS.md) for the exact verification record.

## Security
Never commit API keys, passwords, access tokens, private documents, or production data. Retrieved documents and model output are untrusted. The model is never an authorization boundary.
