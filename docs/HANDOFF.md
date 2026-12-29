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
- Spring application startup and live OpenAI provider request are not verified.
- No user-side action currently blocks further repository work.

## Immediate next actions
1. Add Maven Wrapper and keep CI reproducible.
2. Add PostgreSQL driver, persistence configuration, and schema migrations with the first persistence feature.
3. Add document upload and ingestion pipeline.
4. Implement embeddings, pgvector retrieval, and source citations with permission-aware filters.
5. Add focused identity/access boundaries and tests.
6. Add controlled tool calling and conversation persistence.
7. Add React UI and deployment documentation.
8. Update status and this handoff after meaningful milestones.

## Local-only tasks
When local validation is necessary, provide one consolidated checklist for JDK/Maven, Docker, environment variables, startup, tests, and provider setup. Record those tasks here before asking the user. Never ask for a secret to be pasted into chat.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
