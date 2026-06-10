# Repository Guide

## Build and Test

- Use Java 21.
- Run `./mvnw clean verify`; integration tests require Docker.
- Run the full stack with `docker compose up --build`.

## Design Rules

- Never expose JPA entities from controllers.
- Keep authentication and owner filtering mandatory for document and chat operations.
- Use Flyway for schema changes; keep Hibernate in validation mode.
- Add AI vendors behind `EmbeddingProvider` and `ChatProvider`.
- Keep embedding dimensions synchronized between provider code and migrations.
- Add focused unit tests and a Testcontainers test for persistence or vector-query changes.

## Security

- Do not commit credentials or production JWT secrets.
- Do not log document contents, passwords, tokens, prompts, or provider secrets.
- Treat foreign resource IDs as not found.
