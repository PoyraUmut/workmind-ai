# Architecture

## Style
Modular monolith: one Spring Boot deployable with clear internal module boundaries. No microservices unless a concrete requirement emerges.

## Target stack
Java 21; Spring Boot 3.x; compatible Spring AI 1.x; PostgreSQL with pgvector; React; Docker Compose; JUnit 5 and Testcontainers. Verify official compatibility before pinning versions. Do not combine Boot 3 with Spring AI releases requiring Boot 4.

## Backend packages
- `chat`: chat API and orchestration
- `ai`: provider integration, prompts, model adapters, aggregate chat token and latency metrics
- `document`: upload, validation, extraction, ingestion lifecycle
- `knowledge`: chunking, embeddings, vector retrieval, citations
- `identity`: organizations, users, JWT authentication, role authorization
- `tool`: request-scoped tool definitions, argument validation, pending actions, confirmation, and audit
- `common`: shared errors and cross-cutting primitives
- `config`: framework/infrastructure configuration

Keep controllers thin. Put use-case orchestration in application services. Use DTOs at API boundaries and repositories for persistence.

## Data and retrieval
PostgreSQL is the system of record. Store document metadata, chunks, conversations, messages, citations, pending leave drafts, submitted leave requests, and access relationships relationally; store vectors with pgvector. Flyway owns schema evolution. The first document-ingestion slice uses JDBC for metadata/chunk persistence and a local filesystem storage adapter behind a dedicated component; production object storage must replace the local adapter before deployment. Spring AI uses OpenAI `text-embedding-3-small` (1,536 dimensions) with PgVectorStore/HNSW for vector indexing. Chunk metadata carries document ID, filename, page number, and chunk index. Apply organization and document permission filters in database retrieval before content reaches the model. The initial identity slice creates one Owner per registered organization and issues short-lived HMAC-signed JWTs. The verified organization claim scopes document uploads and vector retrieval; only Owner/Admin roles can upload.

Each chunk retains document ID, display name, page number when available, and chunk identity. Never fabricate citations or page numbers. PDF extraction is page-aware; chunking is bounded and uses a small overlap. The initial upload endpoint is disabled by default until identity and document-level authorization are implemented. The current vector-search service requires a document ID filter, but it does not itself authenticate the caller; application authorization must be performed before invoking it. Chat now retrieves organization-scoped passages and returns source citations with document ID, filename, and page number. Conversations are owned by the creating user and organization; list/history queries enforce both identifiers. Each turn and its citations are persisted. The last 10 prior messages (bounded to 8,000 characters) can clarify follow-up questions, but only retrieved document excerpts count as evidence for company facts. Document-level ACLs beyond organization membership remain future work. The read-only indexed-document inventory is constructed per request with the authenticated organization ID. The leave-request preparation tool is constructed per request with the authenticated user, organization, and conversation IDs; it creates only an expiring pending draft. A user-owned confirmation endpoint performs the state change transactionally and idempotently. The model cannot submit leave requests directly.

## AI usage observability
Chat-completion request counts, response latency, and provider-reported prompt/completion/total token counts are recorded as process-local Micrometer metrics. They are exposed through authenticated Actuator endpoints and reset on restart. Metrics deliberately exclude prompts, answers, document contents, user IDs, and organization IDs. Embedding usage and currency estimates are not currently included.

## AI trust boundary
The model proposes text or tool arguments; application code validates, authorizes, and executes. Documents, retrieved passages, user input, and model output are untrusted. Prompts are not access control.

## API and testing
Version APIs under `/api/v1`; validate inputs; return consistent errors without stack traces or provider secrets; document with OpenAPI. Use unit tests for deterministic rules, integration tests for persistence and boundaries, and a small number of critical end-to-end tests. Live LLM tests are opt-in and excluded from normal CI.
