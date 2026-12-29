# Agent Handoff

## Read first
1. `README.md`
2. `docs/PROJECT_STATUS.md`
3. `docs/DEVELOPMENT_GUIDELINES.md`
4. `docs/ROADMAP.md`
5. Relevant architecture/design docs before changing those areas.

Repository docs are authoritative. Do not rely on chat history where it conflicts with repository state.

## Current state — 2026-12-29
- Repository: `PoyraUmut/workmind-ai`
- Default branch: `main`
- Initial project documentation established.
- No runtime application code or behavior is verified.
- No user-side action currently blocks repository work.

## Immediate next actions
1. Verify official compatibility for Spring AI 1.x and Spring Boot 3.x.
2. Pin versions and create backend Maven scaffold.
3. Add health endpoint, configuration validation, consistent errors, and first chat vertical slice.
4. Add deterministic tests and record checks actually executed.
5. Add PostgreSQL/pgvector Compose and safe environment examples.
6. Update status, roadmap, and this handoff after meaningful milestones.

## Local-only tasks
Do not block repository work if the user cannot access a PC. When local validation is needed, provide one consolidated checklist for prerequisites, env vars, Docker, startup, tests, and provider setup. Record those tasks here before asking the user.

## Progress reporting
Report evidence-based progress at meaningful milestones. Separate repository work from runtime behavior that still needs local verification.
