# Setup

Commands below describe the intended workflow. They are not marked as executed until verified.

## Prerequisites
- Java 21 JDK
- Docker with Compose
- Maven installation is not required; the committed Maven Wrapper downloads the pinned Maven distribution.
- LLM provider API key for live model calls

## Environment
Copy `.env.example` to `.env` and replace placeholder values. Spring Boot imports this file as optional properties, and Docker Compose also reads it. Never commit the real file or paste API keys into chat.

Important variables:
- `OPENAI_API_KEY`: required for live OpenAI requests
- `OPENAI_CHAT_MODEL`: defaults to `gpt-4.1-mini`
- `OPENAI_CHAT_MAX_TOKENS`: defaults to `800` generated tokens per chat completion; adjust deliberately for the response length and cost you want
- `OPENAI_EMBEDDING_MODEL`: defaults to `text-embedding-3-small`; a valid OpenAI API key is required for document indexing
- `SERVER_PORT`: defaults to `8080`
- `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`: local database settings
- `DOCUMENT_STORAGE_LOCATION`: local document file storage directory
- `DOCUMENT_UPLOAD_ENABLED`: defaults to `false`; set to `true` only for local development
- `JWT_SECRET`: HMAC signing secret, at least 32 bytes; replace the example value with a random secret outside local development

The committed `.env.example` contains placeholders only. The Compose password fallback is for local development, not production.

## PostgreSQL + pgvector
Start the database from repository root:

```bash
docker compose up -d postgres
docker compose ps
```

The service uses PostgreSQL 17 with the pgvector image and initializes the `vector` extension on first volume creation. If you change initialization scripts after the volume already exists, the init script will not run again automatically; recreate the local volume only when it is safe to discard local data.


## Full-stack Docker Compose

For a complete local container run, copy .env.example to .env and set a real OPENAI_API_KEY, a strong JWT_SECRET, and DOCUMENT_UPLOAD_ENABLED=true if you intend to test uploads. Keep these values local and never commit .env.

Build and start PostgreSQL, backend, and frontend:

```bash
docker compose up -d --build
docker compose ps
docker compose logs -f backend
```

Open the frontend at http://localhost:3000. The Nginx container proxies /api and /actuator requests to the backend service. The backend is also exposed at http://localhost:8080, and PostgreSQL at localhost:5432.

Stop the services with docker compose down. The PostgreSQL named volume and local data/documents directory are retained. Use docker compose down -v only when you intentionally want to delete the local database volume.

This is a local container deployment, not a production hosting configuration. It still uses local filesystem document storage, has no TLS/reverse-proxy hardening, and requires production-grade secrets, storage, backups, monitoring, and deployment controls before public exposure.

## Backend
From repository root (Windows PowerShell):

```powershell
.\backend\mvnw.cmd -f backend/pom.xml -B -ntp test
.\backend\mvnw.cmd -f backend/pom.xml -B -ntp spring-boot:run
```

The repository includes the official Apache Maven Wrapper 3.3.4 in `backend/`, pinned to Maven 3.9.16 with a SHA-256 checksum for the downloaded distribution. On Windows PowerShell, use `.\backend\mvnw.cmd`; on macOS/Linux, use `./backend/mvnw`. CI uses the same wrapper, so local and CI builds share the Maven version.

## API documentation

The backend includes springdoc-openapi 2.10.3, compatible with the Spring Boot 3.5 line. When the backend is running, open:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

The documentation endpoints are currently unauthenticated to make local exploration straightforward. Set `API_DOCS_ENABLED=false` in the deployment environment to disable both endpoints before public production deployment when the API surface should not be public. Swagger UI does not bypass API authentication; protected API operations still require a valid Bearer JWT.

## Authentication

Create an organization and its first Owner account:

```http
POST /api/v1/auth/register
Content-Type: application/json

{"organizationName":"Example Company","fullName":"Admin User","email":"admin@example.com","password":"use-a-long-password"}
```

The response contains a one-hour Bearer access token. Login uses `POST /api/v1/auth/login` with `email` and `password`. Send the token as `Authorization: Bearer <token>` to chat and document endpoints. Document uploads are restricted to the Owner/Admin role; chat retrieval is scoped to the organization claim in the verified JWT.

This is a portfolio-grade initial authentication slice, not a production identity platform: email verification, password reset, refresh tokens, rate limiting, account lockout, and external identity-provider integration are not implemented. Use a strong random `JWT_SECRET` and do not deploy with the committed local fallback secret.

## PDF document ingestion

The backend exposes `POST /api/v1/documents` as a multipart request with a `file` field. It accepts readable, text-based PDFs up to 10 MB and 200 pages, extracts text page by page, chunks the text with bounded overlap, and stores document metadata/chunks in PostgreSQL, then creates embeddings and indexes them in pgvector. Original files are stored under `DOCUMENT_STORAGE_LOCATION`. The upload response reports `INDEXED` or `EMBEDDING_FAILED`.

Document upload is disabled by default as a safe initial deployment setting. For local verification, set `DOCUMENT_UPLOAD_ENABLED=true`. The endpoint requires a verified Owner/Admin JWT and stores the organization/uploader IDs; chat retrieval is filtered by the verified organization claim. Documents are currently shared across all authenticated users in that organization. Do not deploy publicly until runtime validation and a security review are complete. Scanned/image-only PDFs are not OCR-processed and will be rejected when no text can be extracted.

The storage implementation is a local filesystem adapter for development. It is not a production object-storage solution.

## Chat endpoint
`POST /api/v1/chat`

Request:
```json
{"message":"Hello"}
```

Response includes the conversation ID, answer, citations, and any pending actions requiring confirmation:
```json
{"conversationId":"...","answer":"...","citations":[],"pendingActions":[]}
```

Pass conversationId in subsequent chat requests to continue the same conversation. List the signed-in user's conversations with GET /api/v1/conversations and load a conversation with GET /api/v1/conversations/{id}/messages. Both endpoints enforce organization and user ownership.

## AI tools and leave confirmation

The assistant can use a read-only document inventory tool for questions about available indexed PDFs. It can also prepare a leave request draft when the user explicitly provides start date, end date, and reason. Draft creation does not submit a request.

Pending drafts are listed at GET /api/v1/leave-requests/pending. The signed-in user must explicitly call POST /api/v1/leave-requests/{id}/confirm (or use the UI Confirm button) to submit it. POST /api/v1/leave-requests/{id}/cancel cancels a draft. Drafts expire after 10 minutes. Confirmation is ownership-checked and idempotent. Submitted requests are stored with status SUBMITTED; manager approval/rejection is not implemented.

Messages must be non-blank and at most 4,000 characters. Chat requires a Bearer JWT and searches only the authenticated organization’s indexed documents. Citations are returned only for source labels referenced by the generated answer.

## Health
Spring Boot Actuator exposes public `/actuator/health` plus authenticated, process-local chat metrics at `/actuator/metrics/workmind.ai.requests`, `/actuator/metrics/workmind.ai.tokens`, and `/actuator/metrics/workmind.ai.request.duration`. Token counters are populated only when the chat provider returns usage metadata; embedding usage is not included. Counters reset when the application restarts. Metrics contain no prompt or document text; they are not currency estimates.

## Live RAG evaluation

An opt-in synthetic evaluation is documented in `docs/EVALUATION.md`. It requires Docker and a locally supplied `OPENAI_API_KEY`; it is deliberately excluded from normal CI and uses two fixed questions with a 300-token chat output cap. Do not run it against real customer documents.

## Verification record
No local command has been executed in the user's environment. Record OS and Java/Maven/Docker versions, commands, and pass/fail outcomes after validation.

## Frontend

From the repository root:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend at `http://localhost:8080`. For a production bundle, run `npm run build`. The access token remains in browser memory; refreshing the page signs the user out. Conversation messages and citations are stored in PostgreSQL and are restored after the user signs in again.
