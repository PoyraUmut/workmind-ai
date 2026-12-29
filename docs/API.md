# API Documentation

WorkMind AI exposes a versioned REST API under `/api/v1`. The running backend generates its OpenAPI schema from Spring MVC controllers and request/response types.

## Interactive documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

These endpoints are permitted without a JWT for local exploration. The business API remains protected; Swagger UI does not grant access to protected operations.

## Main endpoints

| Method | Path | Purpose | Authentication |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Create an organization and its first Owner | Public |
| POST | `/api/v1/auth/login` | Authenticate and receive an access token | Public |
| POST | `/api/v1/documents` | Upload and index a PDF | Owner/Admin |
| POST | `/api/v1/chat` | Ask a question or continue a conversation | JWT |
| GET | `/api/v1/conversations` | List the signed-in user's conversations | JWT |
| GET | `/api/v1/conversations/{id}/messages` | Load an owned conversation and its messages | JWT |
| GET | `/api/v1/leave-requests/pending` | List the signed-in user's pending leave drafts | JWT |
| POST | `/api/v1/leave-requests/{id}/confirm` | Explicitly submit a pending leave draft | JWT |
| POST | `/api/v1/leave-requests/{id}/cancel` | Cancel a pending leave draft | JWT |
| GET | `/actuator/health` | Application health | Public |
| GET | `/actuator/metrics/workmind.ai.requests` | Aggregate model request count | JWT |
| GET | `/actuator/metrics/workmind.ai.tokens` | Aggregate prompt/completion/total tokens | JWT |
| GET | `/actuator/metrics/workmind.ai.request.duration` | Aggregate model request latency | JWT |

## Authentication

Register or log in to receive a JWT access token. Send it on protected requests using:

```http
Authorization: Bearer <access-token>
```

Organization and user scope are taken from verified token claims, never from model-generated tool arguments or caller-supplied organization IDs.

## Important workflow semantics

- Document upload is disabled by default. Set `DOCUMENT_UPLOAD_ENABLED=true` only for local testing.
- Chat retrieval is organization-scoped and returns citations when source material is used.
- A leave-request tool call creates a pending draft only. The user must explicitly confirm it before a request is submitted.
- Confirmation is ownership-checked and idempotent. Manager approval/rejection is not implemented.

## AI usage metrics

When the chat provider returns usage metadata, WorkMind records aggregate chat-completion counts, latency, and prompt/completion/total token counters tagged by model. These process-local metrics reset when the application restarts. Embedding calls are not currently included. The metrics do not contain prompts, answers, document content, user IDs, or organization IDs. Query the authenticated Actuator metrics endpoints listed above. For a token category, filter with a tag such as `/actuator/metrics/workmind.ai.tokens?tag=type:prompt`. These are token metrics, not currency estimates; model pricing is deliberately not hardcoded.

## Production note

The OpenAPI and Swagger UI routes are currently public for development convenience. Set `API_DOCS_ENABLED=false` to disable both routes before public production deployment if the API schema should not be exposed. The application still requires production-grade identity controls, TLS, managed storage, backups, monitoring, and secret management before public hosting.
