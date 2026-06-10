package com.portfolio.aidocumentassistant.service;

import com.portfolio.aidocumentassistant.document.PdfTextExtractor;
import com.portfolio.aidocumentassistant.document.TextChunker;
import com.portfolio.aidocumentassistant.domain.Document;
import com.portfolio.aidocumentassistant.domain.DocumentChunk;
import com.portfolio.aidocumentassistant.dto.DocumentDtos.DocumentResponse;
import com.portfolio.aidocumentassistant.embedding.EmbeddingProvider;
import com.portfolio.aidocumentassistant.embedding.VectorStore;
import com.portfolio.aidocumentassistant.exception.DocumentProcessingException;
import com.portfolio.aidocumentassistant.exception.ResourceNotFoundException;
import com.portfolio.aidocumentassistant.repository.DocumentChunkRepository;
import com.portfolio.aidocumentassistant.repository.DocumentRepository;
import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final UserService userService;
    private final PdfTextExtractor pdfTextExtractor;
    private final TextChunker textChunker;
    private final EmbeddingProvider embeddingProvider;
    private final VectorStore vectorStore;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentChunkRepository chunkRepository,
            UserService userService,
            PdfTextExtractor pdfTextExtractor,
            TextChunker textChunker,
            EmbeddingProvider embeddingProvider,
            VectorStore vectorStore) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.userService = userService;
        this.pdfTextExtractor = pdfTextExtractor;
        this.textChunker = textChunker;
        this.embeddingProvider = embeddingProvider;
        this.vectorStore = vectorStore;
    }

    @Transactional
    public DocumentResponse upload(UUID ownerId, MultipartFile file) {
        validatePdf(file);
        try {
            String content = pdfTextExtractor.extract(file.getBytes());
            Document document = documentRepository.save(new Document(
                    safeFilename(file.getOriginalFilename()),
                    "application/pdf",
                    file.getSize(),
                    content,
                    userService.require(ownerId)));
            List<String> chunks = textChunker.chunk(content);
            List<DocumentChunk> persistedChunks = chunkRepository.saveAll(
                    IntStream.range(0, chunks.size())
                            .mapToObj(index -> new DocumentChunk(document, index, chunks.get(index)))
                            .toList());
            chunkRepository.flush();
            for (DocumentChunk chunk : persistedChunks) {
                vectorStore.saveEmbedding(chunk.getId(), embeddingProvider.embed(chunk.getContent()));
            }
            return toResponse(document, chunks.size());
        } catch (IOException ex) {
            throw new DocumentProcessingException("Unable to read uploaded file", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> list(UUID ownerId) {
        return documentRepository.findAllByOwnerIdOrderByUploadedAtDesc(ownerId).stream()
                .map(document -> toResponse(document, Math.toIntExact(chunkRepository.countByDocumentId(document.getId()))))
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse get(UUID ownerId, UUID documentId) {
        Document document = requireOwned(ownerId, documentId);
        return toResponse(document, Math.toIntExact(chunkRepository.countByDocumentId(documentId)));
    }

    @Transactional
    public void delete(UUID ownerId, UUID documentId) {
        documentRepository.delete(requireOwned(ownerId, documentId));
    }

    private Document requireOwned(UUID ownerId, UUID documentId) {
        return documentRepository.findByIdAndOwnerId(documentId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DocumentProcessingException("A non-empty PDF file is required");
        }
        String filename = file.getOriginalFilename();
        boolean pdfName = filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".pdf");
        boolean pdfType = "application/pdf".equalsIgnoreCase(file.getContentType());
        if (!pdfName && !pdfType) {
            throw new DocumentProcessingException("Only PDF files are supported");
        }
    }

    private String safeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "document.pdf";
        }
        return filename.replace('\\', '/').substring(filename.replace('\\', '/').lastIndexOf('/') + 1);
    }

    private DocumentResponse toResponse(Document document, int chunks) {
        return new DocumentResponse(
                document.getId(),
                document.getFilename(),
                document.getContentType(),
                document.getFileSize(),
                document.getUploadedAt(),
                chunks);
    }
}
