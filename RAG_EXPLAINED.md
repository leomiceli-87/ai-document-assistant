# RAG Explained

Retrieval-Augmented Generation gives a language model selected private context at question time instead of expecting the model to know the document.

## Ingestion

1. PDFBox extracts text from an uploaded PDF.
2. The text is normalized and split into overlapping chunks.
3. Each chunk receives an embedding.
4. PostgreSQL stores text, metadata, and its `vector(384)` representation.

Overlap reduces the chance that a sentence spanning a boundary loses its surrounding meaning.

## Retrieval

The question is embedded with the same provider. pgvector computes cosine distance using `<=>`, scopes candidates to the authenticated user, optionally filters selected documents, and returns the top `K` chunks.

## Generation

The prompt contains explicit grounding instructions, labelled context chunks, and the question. The chat provider returns an answer while the API independently returns structured source metadata. The source snapshot is persisted with chat history.

## Why PostgreSQL and pgvector

For this project, pgvector keeps transactional metadata and embeddings in one operational system. It reduces infrastructure complexity while supporting exact and HNSW-indexed similarity search. A dedicated vector database can be introduced later behind `VectorStore` if scale or retrieval features justify it.
