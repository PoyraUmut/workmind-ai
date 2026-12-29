# Agent Handoff

## Read first
1. README.md
2. docs/PROJECT_STATUS.md
3. docs/DEVELOPMENT_GUIDELINES.md
4. docs/ROADMAP.md
5. Relevant architecture/design docs before changing those areas.

Repository docs are authoritative. Do not rely on chat history where it conflicts with repository state.

## Current state — 2026-12-29
- Repository: PoyraUmut/workmind-ai, default branch main.
- Backend: Java 21, Spring Boot 3.5.6, Spring AI 1.1.8.
- Implemented: organization registration/login, BCrypt password hashes, short-lived HS256 JWTs, Owner/Admin PDF upload, page-aware PDF extraction, chunking, PostgreSQL/Flyway persistence, OpenAI embeddings, pgvector retrieval, organization-scoped RAG, and source citations.
- Implemented: React + TypeScript workspace UI for registration/login, PDF upload, cited chat, conversation history, and pending leave confirmation.
- Conversation history is stored in PostgreSQL with normalized citations. A user can list and restore only their own conversations. Follow-up context is limited to the last 10 messages and 8,000 characters.
- Read-only AI tool: listIndexedCompanyDocuments. It is attached per chat request and receives the organization ID from the verified JWT; the model cannot choose a tenant.
- Write-workflow tool: prepareLeaveRequest. It creates a pending draft with a 10-minute expiry and never submits the request. The authenticated user must explicitly confirm through POST /api/v1/leave-requests/{id}/confirm. A cancel endpoint is also available. Repeated draft preparation with identical details in one conversation reuses the existing unexpired draft. Confirmation is ownership-checked, transactional, and idempotent.
- Leave requests are stored with status SUBMITTED; manager approval/rejection and notifications are not implemented.
- Backend CI run 89 passed all 14 tests (0 failures, 0 skips) on commit c03dbe00cdd84ee20da03bf888206dc854b817cd. Tests include organization-filtered retrieval request construction and citation metadata mapping. Flyway V6 adds a partial unique index so repeated/concurrent identical draft preparations cannot create duplicate active drafts.
- Frontend CI run 14 passed TypeScript checks and the Vite production build on commit 6d5c51fe732f1d7e7be1f573ec61a5772c0f95c7.
- PostgreSQL Testcontainers CI verifies Flyway migrations through V6, pgvector initialization, document persistence, conversation history/citations, user isolation, and the leave-request confirmation workflow.
- Backend and frontend Dockerfiles plus a full-stack Compose definition are present. Nginx proxies API requests to Spring Boot; PostgreSQL and local document storage use persistent volumes.
- Container CI run 7 passed on commit df63082d5c28049610ae5669fe698ccabf989221: Compose configuration validated, both images built, all three services started, backend health and frontend response passed, and the stack was cleaned up. No user-local Docker Compose startup, browser-to-backend flow, or live OpenAI chat/embedding/tool call is verified. Upload remains disabled by default until local verification.

## Immediate next actions
1. Add Maven Wrapper and use it consistently in CI and setup docs.
2. Use the starter evaluation fixture and rubric in backend/src/test/resources/evaluation/rag-cases.json and docs/EVALUATION.md. Add a live/opt-in model runner only after creating a synthetic policy corpus; keep normal CI deterministic.
3. Add finer document-level ACLs only if the product needs private documents within an organization.
4. Decide whether manager approval/rejection is worth implementing for the portfolio; do not imply it already exists.
5. Container images are local-run ready but not a production deployment. Add TLS/reverse-proxy, object storage, backups, monitoring, and deployment secrets before public hosting. Then run the consolidated local verification below.

## Local-only tasks
When the user has PC access, run one consolidated verification pass:
1. Copy .env.example to .env; set a real OPENAI_API_KEY, a strong JWT_SECRET, and DOCUMENT_UPLOAD_ENABLED=true for local testing only. This flag is mapped through application.yml. Never commit .env or share secrets in chat.
2. For the complete container workflow, run docker compose up -d --build and open http://localhost:3000. Alternatively, run docker compose up -d postgres and start backend/frontend separately.
3. Run mvn -f backend/pom.xml test (includes PostgreSQL Testcontainers integration tests).
4. Run mvn -f backend/pom.xml spring-boot:run and confirm Flyway V1–V5 and PgVectorStore initialization complete.
5. In a second terminal, run cd frontend && npm install && npm run dev, then open http://localhost:5173.
6. Register an organization, upload a small text-based PDF, confirm it reaches INDEXED, ask a question whose answer is in that PDF, and verify the filename/page citation.
7. Ask the assistant to prepare a leave request with dates and a reason. Confirm that no leave row is created before the user clicks Confirm; then verify one SUBMITTED leave request exists and repeated confirmation does not create a duplicate.
8. Verify another user cannot access the first user's conversation or pending leave draft, and verify unauthenticated requests are rejected.

Record OS and Java/Maven/Docker versions and pass/fail outcomes. Never ask for a secret to be pasted into chat.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
