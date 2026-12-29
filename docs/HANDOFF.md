# Agent Handoff

## Read first
1. `README.md`
2. `docs/PROJECT_STATUS.md`
3. `docs/DEVELOPMENT_GUIDELINES.md`
4. `docs/ROADMAP.md`
5. Relevant architecture/design docs before changing those areas.

Repository docs are authoritative. Do not rely on chat history where it conflicts with repository state.

## Current state — 2026-12-29
- Repository: `PoyraUmut/workmind-ai`, default branch `main`.
- Initial project documentation is present.
- Backend Maven scaffold and initial LLM chat endpoint are authored.
- Controller tests and Java 21 GitHub Actions CI are present.
- CI run 1 passed on commit `5b19d2440c2dd2005af4566e03fd2ff51cda4ca1`; backend compilation and the authored tests passed.
- PostgreSQL 17 + pgvector Docker Compose service and extension initialization script are present but have not been run.
- PDF upload/ingestion slice is authored: PDF validation, PDFBox page extraction, 1,200-character overlapping chunks, Flyway schema, JDBC persistence, and local filesystem storage.
- GitHub Actions run 13 passed on commit `1283f7bc3026a876d63f9600e25be527fa5e596b`; 6 tests passed with 0 failures (3 chunker + 3 chat controller).
- Upload is disabled by default. It now requires a verified Owner/Admin JWT and stores organization/uploader ownership; documents are shared organization-wide. Keep disabled until local runtime verification and a security review.
- Organization registration/login, HS256 JWT authentication, Owner/Admin upload authorization, organization-scoped retrieval, and cited RAG chat are implemented.
- PostgreSQL Testcontainers integration tests verify Flyway migrations, pgvector extension/vector_store initialization, and organization-owned document/chunk persistence.
- Testcontainers is pinned to 1.21.4 to support current Docker API versions. GitHub Actions run 52 passed on commit `773ffa903964ab20b06c40e599aa5acdc9ddcaf0`; all 9 tests passed with 0 skips.
- React + TypeScript UI is implemented for registration/login, PDF upload, cited chat, and persistent conversation history; Vite proxies API requests to the backend.
- Frontend CI run 8 passed the TypeScript check and production build on commit `e0d687b3a15de90aeb6713ec2e8570459ee3fb55`.
- Conversation history is stored per user, with messages and citations. Backend CI run 67 passed all 11 tests, including Testcontainers coverage for conversation persistence and ownership isolation.
- A first Spring AI `@Tool` is exposed per request: `listIndexedCompanyDocuments`. It returns only indexed-document metadata for the JWT-verified organization.
- A second per-request tool, `prepareLeaveRequest`, creates a 10-minute pending draft only. It cannot submit the request. The authenticated user must explicitly confirm through `POST /api/v1/leave-requests/{id}/confirm`; cancellation is also supported. Confirmation checks organization/user ownership and is transactionally idempotent.
- The React UI displays pending drafts and requires a user click to confirm or cancel. Backend CI run 82 passed all 12 tests on commit `cf9e386e02abfc042923f529afb3b470d290af67`; frontend CI run 14 passed the TypeScript check and production build on commit `6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7`.
- The leave workflow records a request as `SUBMITTED`; manager approval/rejection is not implemented.
- Frontend CI run 8 passed the TypeScript check and production build on commit `e0d687b3a15de90aeb6713ec2e8570459ee3fb55`.
- No local Docker Compose startup, browser flow, or live OpenAI chat/embedding call is verified.
- No user-side action currently blocks further repository work.

## Immediate next actions
1. Add Maven Wrapper and keep CI reproducible.
2. Add PostgreSQL/Testcontainers integration tests for migrations, vector metadata filters, and document ingestion.
3. Add document-level ACLs if the product requires private documents within one organization.
4. Expand the leave workflow only if useful: manager approval/rejection and notifications are not implemented. Keep all AI-triggered side effects behind user confirmation.
5. Add evaluation, deployment, and operational safeguards.
6. Add Maven Wrapper and complete production-readiness checks.
7. Update status and this handoff after meaningful milestones.

## Local-only tasks
When the user has PC access, run one consolidated verification pass:
1. Copy `.env.example` to `.env`; set real `OPENAI_API_KEY`, a strong `JWT_SECRET`, and `DOCUMENT_UPLOAD_ENABLED=true` for local testing only.
2. Run `docker compose up -d postgres` and confirm the container is healthy.
3. Run `mvn -f backend/pom.xml test` (includes Testcontainers integration tests; Testcontainers 1.21.4 is pinned for current Docker API compatibility).
4. Run `mvn -f backend/pom.xml spring-boot:run` and confirm Flyway migrations and PgVectorStore initialization complete.
5. In a second terminal, run `cd frontend && npm install && npm run dev`, then open `http://localhost:5173`.
6. Register an organization, log in, upload a small text-based PDF, confirm status `INDEXED`, then ask a question whose answer is in that PDF and verify citation filename/page.
7. Confirm an unauthenticated chat request is rejected, another organization cannot retrieve a document, and another user cannot access a private conversation.

Record OS and Java/Maven/Docker versions and pass/fail outcomes. Never ask for a secret to be pasted into chat.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
