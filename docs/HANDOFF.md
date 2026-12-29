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
- Upload is disabled by default until authentication and document-level authorization are implemented. Do not expose it publicly.
- Spring application startup and live OpenAI provider request are not verified.
- No user-side action currently blocks further repository work.

## Immediate next actions
1. Add Maven Wrapper and keep CI reproducible.
2. Add PostgreSQL/Testcontainers integration tests for migrations, vector metadata filters, and document ingestion.
3. Add document-level ACLs if the product requires private documents within one organization.
4. Add conversation persistence and context-aware chat history.
5. Add a React UI for registration, login, PDF upload, and cited chat.
6. Add narrowly scoped tool calling with application authorization and confirmation.
7. Add evaluation, deployment, and operational safeguards.
8. Update status and this handoff after meaningful milestones.

## Local-only tasks
When local validation is necessary, provide one consolidated checklist for JDK/Maven, Docker, environment variables, startup, tests, and provider setup. Record those tasks here before asking the user. Never ask for a secret to be pasted into chat.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
