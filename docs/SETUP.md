# Setup

This guide is expanded as implementation files are added. Commands must not be labelled tested until executed.

## Prerequisites
- Java 21 JDK
- Maven wrapper (preferred)
- Node.js LTS and npm
- Docker with Compose
- LLM provider API key for live calls

## Secrets
Keep local secrets in environment variables or an ignored `.env`. Commit only placeholder values in `.env.example`. Never commit API keys, passwords, access tokens, private company documents, or production data.

## Planned local services
Docker Compose will provide PostgreSQL with pgvector. Image tag, ports, database credentials, and environment variable names will be recorded when the compose file is implemented.

## Planned commands
```bash
./mvnw -f backend/pom.xml test
./mvnw -f backend/pom.xml spring-boot:run
cd frontend && npm ci && npm run dev
```
These are placeholders until files exist and commands are verified.

## Verification record
Record OS and Java/Node/Docker versions, commands, and pass/fail outcomes after local validation. Never report an unrun command as successful.
