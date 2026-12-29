# Setup

Commands below describe the intended workflow. They are not marked as executed until verified.

## Prerequisites
- Java 21 JDK
- Maven 3.9+
- Docker with Compose (database phase)
- LLM provider API key for live model calls

## Backend
From repository root:

```bash
mvn -f backend/pom.xml test
mvn -f backend/pom.xml spring-boot:run
```

The Maven Wrapper will be added so contributors can build without a separately installed Maven version.

## Environment
Copy `.env.example` values into your shell or IDE run configuration. Set `OPENAI_API_KEY` to a valid key before making live chat requests. Never commit the real key. The fallback placeholder allows configuration to be present but cannot authenticate provider requests.

Optional settings:
- `OPENAI_CHAT_MODEL` (default: `gpt-4.1-mini`)
- `SERVER_PORT` (default: `8080`)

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
Spring Boot Actuator exposes the health endpoint at `/actuator/health`.

## Verification record
Not yet run in a local environment. Record OS and Java/Maven/Docker versions, commands, and pass/fail outcomes after execution.
