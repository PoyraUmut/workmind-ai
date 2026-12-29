# Agent Handoff

## Read first
1. README.md
2. docs/PROJECT_STATUS.md
3. docs/DEVELOPMENT_GUIDELINES.md
4. docs/ROADMAP.md
5. Relevant architecture/design docs before changing those areas.

Repository documentation is authoritative. Do not rely on chat history where it conflicts with repository state.

## Current state — 2026-12-30
- Repository: PoyraUmut/workmind-ai, default branch main.
- Backend: Java 21, Spring Boot 3.5.6, Spring AI 1.1.8, PostgreSQL 17 + pgvector.
- Implemented: organization registration/login, BCrypt password hashes, short-lived HS256 JWTs, Owner/Admin PDF upload, page-aware PDF extraction, chunking, PostgreSQL/Flyway persistence, OpenAI embeddings, pgvector retrieval, organization-scoped RAG, and source citations.
- Implemented: React + TypeScript UI for registration/login, PDF upload, cited chat, conversation history, and pending leave confirmation.
- Conversation history is stored in PostgreSQL with normalized citations. A user can list and restore only their own conversations. Follow-up context is bounded to the last 10 messages and 8,000 characters.
- Read-only AI tool: listIndexedCompanyDocuments. It receives the organization ID from verified JWT context; the model cannot choose a tenant.
- Write-workflow tool: prepareLeaveRequest. It creates a pending draft with a 10-minute expiry and never submits it. The signed-in user must explicitly confirm via POST /api/v1/leave-requests/{id}/confirm. Cancel is available. Repeated identical draft preparation in one conversation reuses the active draft. Confirmation is ownership-checked, transactional, and idempotent.
- Leave requests are stored as SUBMITTED after confirmation. Manager approval/rejection and notifications are intentionally out of scope for this focused AI portfolio demo.
- Flyway migrations are V1–V6. PostgreSQL 17 Testcontainers CI covers migrations, pgvector initialization, document persistence, conversation history/citations, user isolation, and leave confirmation.
- Backend CI run 90 passed all 14 tests (0 failures, 0 skips) on commit 954b70886b33601039f2322a9c8f7fdc305cf660.
- Frontend CI run 14 passed TypeScript checks and Vite production build on commit 6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7.
- Container CI run 9 passed Compose validation, image builds, PostgreSQL/backend/frontend startup, backend health, and frontend response on commit 954b70886b33601039f2322a9c8f7fdc305cf660.
- RAG evaluation fixture/rubric exists; no live-model benchmark has been run.
- OpenAPI/Swagger UI dependency 2.10.3 has been added for the Spring Boot 3.5 line. Swagger/OpenAPI routes are permitted in SecurityConfiguration. Backend CI run 92 passed all 14 tests (0 failures, 0 skips), and Container CI run 11 passed Compose validation, both image builds, full-stack startup, backend health, and frontend HTTP smoke checks on commit 39af051803adfd5cf6517659ffe05bffe855e5d9.
- DocumentIngestionServiceTest now generates a real one-page PDF with PDFBox and verifies extracted page text is handed to relational persistence and the embedding index adapter. Backend CI run 93 passed all 16 tests (0 failures, 0 skips) on commit 42d6d09abd1974a0a62224ce6615ff28f1344885. The embedding adapter itself is mocked in this unit test; live OpenAI/pgvector integration remains unverified.
- Official Apache Maven Wrapper Plugin 3.3.4 generated `backend/mvnw`, `backend/mvnw.cmd`, and `backend/.mvn/wrapper/maven-wrapper.properties`, pinned to Maven 3.9.16. GitHub Actions executed the wrapper and passed all 16 backend tests (0 failures, 0 skips) in run 52615519475. The one-time bootstrap workflow removed itself after committing the generated files.
- Added `backend/src/test/resources/evaluation/synthetic-policy-corpus.txt` and `LiveRagEvaluationTest`. It is gated by `WORKMIND_LIVE_EVAL=true`, uses one generated one-page synthetic PDF, makes two fixed chat requests, caps chat output at 300 tokens, and requires Docker plus `OPENAI_API_KEY`. It tests a cited answer, embedded prompt-injection resistance, and abstention. It has not been run with a real API key.
- Regular Backend CI now invokes `./mvnw -B -ntp test` from `backend/`. Backend CI run 102 (52616898520) passed 18 tests, 0 failures, 0 errors, and 1 intentionally skipped opt-in live evaluation.
- `PgVectorIngestionIntegrationTest` uses a deterministic test EmbeddingModel with PostgreSQL/pgvector Testcontainers. It verifies two synthetic PDF uploads, persisted vector rows, retrieval, and organization filtering without OpenAI credentials. Backend CI run 102 passed.
- `AiUsageMetrics` records aggregate chat-completion request counts, latency, and prompt/completion/total token counters when provider usage metadata is available. Metrics are process-local, reset on restart, and are exposed through authenticated `/actuator/metrics` endpoints. Embedding usage is not included. No prompt, answer, document text, user ID, or organization ID is stored in metric tags. Backend CI run 106 passed 20 tests with one intentionally skipped live evaluation.
- `OPENAI_CHAT_MAX_TOKENS` caps generated chat output and defaults to 800; the value is configurable by environment. Backend CI run 108 and Container CI run 26 passed after this configuration change. Container CI run 24 passed Compose validation, both image builds, full-stack startup, backend health, and frontend HTTP response on the same commit.
- Container CI run 20 passed Compose validation, both image builds, full-stack startup, backend health, and frontend HTTP response on commit 4a58cee0b6b6dd1c82cd145514566d84d42ffdaa.
- No user-local Docker Compose startup, browser flow, or live OpenAI request is verified. Upload remains disabled by default.

## Immediate next actions
1. When a safe local API key and Docker are available, run the opt-in synthetic RAG evaluation exactly as documented in `docs/EVALUATION.md`; record actual pass/fail and provider usage without storing secrets.
2. Complete user-local Docker Compose and browser verification when the user has PC access.
3. Keep the opt-in live evaluation and any public deployment behind explicit local credentials and production safeguards; do not request secrets in chat.

## Local-only verification
When the user has PC access:
1. Copy .env.example to .env; set a real OPENAI_API_KEY, a strong JWT_SECRET, and DOCUMENT_UPLOAD_ENABLED=true for local testing only. Never commit .env or ask the user to paste secrets into chat.
2. Run docker compose up -d --build and open http://localhost:3000.
3. Run backend tests with `.\backend\mvnw.cmd -f backend/pom.xml -B -ntp test` (Windows PowerShell), or `./backend/mvnw -f backend/pom.xml -B -ntp test` (macOS/Linux).
4. Register an organization, upload a small text-based PDF, wait for INDEXED, ask a question answered by that PDF, and verify the filename/page citation.
5. Ask the assistant to prepare a leave request with dates and reason. Verify no leave request is submitted before clicking Confirm; then verify one SUBMITTED request exists and repeated confirmation creates no duplicate.
6. Verify a second user cannot access the first user's conversation or pending leave draft; verify unauthenticated API requests are rejected.
7. Open http://localhost:8080/swagger-ui.html and http://localhost:8080/v3/api-docs; verify the UI and generated schema load.
8. Record OS and Java/Maven/Docker versions and pass/fail results. Do not record secrets.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository implementation from local runtime behavior and live-provider verification.
