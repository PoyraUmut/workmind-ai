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
- Controller tests and Java 21 GitHub Actions CI are present. The first workflow run had entered the Maven test step but had not yet returned a final result when this status was written.
- PostgreSQL 17 + pgvector Docker Compose service and extension initialization script are present.
- No build, test, application startup, database startup, or live provider call is currently marked verified.
- No user-side action currently blocks further repository work.

## Immediate next actions
1. Check the latest GitHub Actions run and fix any build/test failures.
2. Add Maven Wrapper and ensure reproducible builds.
3. Add PostgreSQL driver, persistence configuration, and schema migrations when implementing document/conversation persistence.
4. Complete the chat slice with startup and provider verification.
5. Implement document ingestion, retrieval, citations, and permission enforcement in roadmap order.
6. Update status and this handoff after meaningful milestones.

## Local-only tasks
When local validation is necessary, provide one consolidated checklist for JDK/Maven, Docker, environment variables, startup, tests, and provider setup. Record those tasks here before asking the user. Never ask for a secret to be pasted into chat.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
