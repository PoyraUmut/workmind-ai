# Project Status

Last updated: 2026-12-30

## Implemented

- Java 21, Spring Boot 3.5.6, Spring AI 1.1.8 modular monolith.
- Organization registration/login, BCrypt password hashing, HS256 JWT authentication, Owner/Admin document-upload authorization.
- PDF validation, page-aware extraction, chunking, PostgreSQL persistence, OpenAI embeddings, pgvector indexing, organization-scoped retrieval, and source citations.
- Persistent conversations, bounded follow-up context, user/organization ownership checks, and citation history.
- Read-only AI document inventory tool, scoped to the organization from the verified JWT.
- Confirmation-gated leave request workflow: AI prepares an expiring draft; only explicit user confirmation submits it. Ownership checks, transactional confirmation, and idempotency are implemented.
- React + TypeScript UI for authentication, PDF upload, cited chat, conversation history, and pending leave confirmation.
- PostgreSQL 17 + pgvector, Flyway V1–V6, Docker Compose, backend/frontend Dockerfiles, Nginx.
- OpenAPI/Swagger UI; set API_DOCS_ENABLED=false to disable the documentation routes.
- Official Apache Maven Wrapper Plugin 3.3.4 scripts in backend/, pinned to Maven 3.9.16 with a SHA-256 distribution checksum. Regular Backend CI uses the wrapper.
- Aggregate chat-completion request count, latency, and provider-reported prompt/completion/total token metrics through authenticated Actuator endpoints. Metrics are process-local, reset on restart, exclude embeddings, and contain no prompt/document/user/organization data.
- Configurable generated chat output cap: OPENAI_CHAT_MAX_TOKENS, default 800.
- Deterministic PostgreSQL/pgvector integration test uses a test embedding model to verify PDF ingestion, vector persistence, retrieval, and organization isolation without an API key.
- Opt-in live RAG evaluation uses a fictional policy corpus, one generated PDF, two fixed questions, a 300-token output cap, and requires WORKMIND_LIVE_EVAL=true, Docker, and a private OPENAI_API_KEY.

## Latest verified CI

- Backend CI run [109](https://github.com/PoyraUmut/workmind-ai/actions/runs/52618270119): 20 tests, 0 failures, 0 errors, 1 intentionally skipped live-provider evaluation. This run also verified the Maven distribution checksum.
- Container CI run [27](https://github.com/PoyraUmut/workmind-ai/actions/runs/52618270126): Compose validation, backend/frontend image builds, full-stack startup, backend health, and frontend HTTP response all passed.
- Frontend CI run 14: TypeScript check and Vite production build passed.
- Live provider evaluation is skipped in normal CI by design; no real OpenAI request has been verified in this project session.

## Runtime verification still required

- User-local Docker Compose and Spring Boot startup.
- Live OpenAI chat and embedding requests.
- Browser verification of PDF upload → indexing → cited answer.
- Browser verification of leave draft → explicit confirmation → submitted request.
- Local verification of Swagger UI and authenticated Actuator metrics.

CI verifies automated tests and container startup in GitHub Actions. It does not prove the user's local/browser workflow or live provider credentials.

## Remaining work

- Run the opt-in synthetic RAG evaluation locally with Docker and a private API key. Record pass/fail and provider usage without storing secrets.
- Complete user-local Docker Compose and browser verification when PC access is available.
- If public hosting is later planned, add managed object storage, TLS/reverse proxy, backups, monitoring, production secret management, and production identity controls.

## Intentionally out of scope

- Manager approval/rejection and notifications for leave requests. The workflow demonstrates user-confirmed tool side effects, not a full HR system.
- Fine-grained document-level ACLs. Current policy shares indexed documents across authenticated users in the same organization.
- OCR for scanned/image-only PDFs.
- Microservices and unrelated HR/CRM modules.
