# AI Design

## Provider Abstractions

`EmbeddingProvider` converts text to a fixed-size vector. `ChatProvider` receives the question, complete prompt, and retrieved chunks. This boundary prevents controllers and domain services from depending on a vendor SDK.

## Local Embeddings

The local provider hashes normalized tokens into 384 dimensions and L2-normalizes the result. It is deterministic, fast, offline, and suitable for architecture demonstrations and repeatable tests. It is not presented as a replacement for a trained semantic embedding model in production.

## Local Answering

The local chat provider selects sentences with the highest overlap with question terms. It returns extractive evidence and clearly labels itself. This gives the repository useful behavior without fake model calls, secrets, or brittle network tests.

## Production Provider Checklist

- Keep vector dimensions aligned with the Flyway column definition.
- Batch document embedding requests.
- Configure connection/read timeouts and bounded retries.
- Avoid logging prompts, tokens, document text, and secrets.
- Track model name and version for reproducibility.
- Evaluate retrieval recall and grounded-answer quality before rollout.
- Apply provider content and data-retention policies appropriate to the documents.
