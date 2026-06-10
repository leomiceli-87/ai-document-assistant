# AI Document Assistant

[![Java](https://img.shields.io/badge/Java-21-ED8B00)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-pgvector-4169E1)](https://github.com/pgvector/pgvector)

Production-oriented REST API for uploading private PDF documents and asking grounded questions about their content. The project demonstrates a complete Retrieval-Augmented Generation (RAG) pipeline, JWT authentication, tenant-safe vector search, database migrations, automated tests, containers, and CI.

The default AI providers are deterministic and local. The application therefore runs without external accounts or API keys while retaining clean provider interfaces for OpenAI, Gemini, or another model platform.

## RAG Architecture

```mermaid
flowchart LR
    U[Authenticated user] --> API[Spring REST API]
    API --> PDF[PDFBox extraction]
    PDF --> C[Overlapping text chunks]
    C --> E[Embedding provider]
    E --> V[(PostgreSQL + pgvector)]
    U --> Q[Question]
    Q --> QE[Question embedding]
    QE --> S[Owner-filtered cosine search]
    V --> S
    S --> P[Prompt builder]
    P --> L[Chat provider]
    L --> A[Answer + sources]
    A --> H[(Chat history)]
```

Every semantic query joins chunks to documents and filters by the authenticated owner before ranking vectors. See [ARCHITECTURE.md](ARCHITECTURE.md) and [AI_DESIGN.md](AI_DESIGN.md).

## Technology

- Java 21, Spring Boot 3, Maven
- Spring Web, Validation, Security, Data JPA
- JWT authentication with BCrypt password hashing
- PostgreSQL 16, pgvector, Flyway
- Apache PDFBox 3
- OpenAPI 3 and Swagger UI
- JUnit 5, Mockito, Testcontainers
- Docker, Docker Compose, GitHub Actions

## Run Locally

Prerequisites: Docker and Docker Compose.

```bash
docker compose up --build
```

The API is available at `http://localhost:8080`; Swagger UI is at
`http://localhost:8080/swagger-ui.html`.

To run PostgreSQL only and start the API through Maven:

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

Windows:

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

Configuration is environment-driven. In production, set at least:

```text
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://host:5432/database
DB_USERNAME=...
DB_PASSWORD=...
JWT_SECRET=<base64-encoded secret of at least 32 bytes>
```

## API Examples

Register, upload, and ask:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"developer@example.com","password":"strong-password","displayName":"Developer"}'

curl -X POST http://localhost:8080/api/documents \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@architecture.pdf"

curl -X POST http://localhost:8080/api/chat/ask \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"question":"What are the main architectural decisions?","topK":5}'
```

Complete examples are in [API_EXAMPLES.md](API_EXAMPLES.md).

## Test

The integration suite starts a disposable pgvector-enabled PostgreSQL instance:

```bash
./mvnw clean verify
```

Docker must be running for Testcontainers.

## CI Pipeline

`.github/workflows/ci.yml` runs on pushes and pull requests:

1. Checkout.
2. Install Temurin Java 21 with Maven caching.
3. Run `./mvnw clean verify`.
4. Build the production Docker image.

## What This Project Demonstrates

- Clean separation between API DTOs, domain entities, services, repositories, and infrastructure.
- Secure multi-user data isolation enforced in repository and vector-search queries.
- End-to-end PDF ingestion, chunking, embedding, retrieval, prompt construction, and answer generation.
- Provider abstractions that isolate AI vendor integrations from application use cases.
- Reproducible schema evolution, environment-based configuration, containerization, and CI.
- Unit testing of core logic and integration testing against the real database extension.

## Future Improvements

- Add production providers for OpenAI, Gemini, or self-hosted embedding/chat models.
- Process large uploads asynchronously with an outbox and message broker.
- Store original files in S3-compatible object storage and add malware scanning.
- Add hybrid BM25/vector retrieval, reranking, citations, and evaluation datasets.
- Add refresh tokens, account administration, rate limits, audit events, and observability.
- Provision managed infrastructure using Terraform and deploy to Kubernetes or ECS.

## Documentation

- [Architecture](ARCHITECTURE.md)
- [AI design](AI_DESIGN.md)
- [RAG explained](RAG_EXPLAINED.md)
- [API examples](API_EXAMPLES.md)
- [Mermaid source](docs/architecture.mmd)

## License

This portfolio project is provided for educational and demonstration purposes.
