# Setup

Commands below describe the intended workflow. They are not marked as executed until verified.

## Prerequisites
- Java 21 JDK
- Maven 3.9+
- Docker with Compose
- LLM provider API key for live model calls

## Environment
Copy `.env.example` to `.env` and replace placeholder values. Never commit the real file or paste API keys into chat.

Important variables:
- `OPENAI_API_KEY`: required for live OpenAI requests
- `OPENAI_CHAT_MODEL`: defaults to `gpt-4.1-mini`
- `SERVER_PORT`: defaults to `8080`
- `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`: local database settings

The committed `.env.example` contains placeholders only. The Compose password fallback is for local development, not production.

## PostgreSQL + pgvector
Start the database from repository root:

```bash
docker compose up -d postgres
docker compose ps
```

The service uses PostgreSQL 17 with the pgvector image and initializes the `vector` extension on first volume creation. If you change initialization scripts after the volume already exists, the init script will not run again automatically; recreate the local volume only when it is safe to discard local data.

## Backend
From repository root:

```bash
mvn -f backend/pom.xml test
mvn -f backend/pom.xml spring-boot:run
```

The Maven Wrapper will be added so contributors can build without separately installing Maven.

## Chat endpoint
`POST /api/v1/chat`

Request:
```json
{"message":"Hello"}
```

Response:
```json
{"answer":"..."}
```

Messages must be non-blank and at most 4,000 characters. The API returns a generic provider error response rather than exposing provider exception details.

## Health
Spring Boot Actuator exposes `/actuator/health`.

## Verification record
No local command has been executed in the user's environment. Record OS and Java/Maven/Docker versions, commands, and pass/fail outcomes after validation.
