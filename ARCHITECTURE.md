# Architecture

## Style

The application is a modular monolith organized by technical responsibility. Controllers handle HTTP concerns, services own use cases and transactions, repositories provide persistence, and provider interfaces isolate AI infrastructure.

| Package | Responsibility |
|---|---|
| `controller` | REST endpoints and authenticated principal |
| `service` | User, authentication, and document use cases |
| `domain` | Internal JPA entities |
| `dto` | Validated request and response contracts |
| `mapper` | Entity-to-DTO mapping |
| `document` | PDF extraction and chunking |
| `embedding` | Embedding provider and pgvector access |
| `rag` | Retrieval, prompts, answers, and history |
| `ai` | Chat provider abstraction |
| `security` | JWT parsing and authentication |
| `config` | Security, OpenAPI, and typed properties |
| `exception` | Centralized API errors |

## Data Ownership

`Document.owner_id` and `ChatHistory.user_id` establish tenancy. Document reads use `(id, ownerId)`, and vector search includes `WHERE d.owner_id = :ownerId` before similarity ordering. An unknown or foreign document therefore behaves as not found and cannot leak metadata or content.

## Transactions

- Registration persists one user and emits a JWT after persistence.
- Upload extracts text first, then atomically persists the document, chunks, and vectors.
- Asking retrieves context, generates an answer, and persists the answer with its source snapshot.
- Deleting a document cascades to chunks at database level.

## Persistence

Flyway owns schema creation. Hibernate runs with `ddl-auto=validate`; it cannot silently mutate production tables. Embeddings are written and queried using JDBC because vector distance operators are database-specific, while aggregate persistence uses Spring Data JPA.

## Extension Points

Implement `EmbeddingProvider` or `ChatProvider`, select the implementation through configuration, and leave the use-case layer unchanged. A production integration should add timeouts, retries, rate-limit handling, metrics, and provider-specific secret configuration.
