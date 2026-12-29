package com.workmind.document.application;

import com.workmind.document.api.DocumentController.DocumentUploadResponse;
import com.workmind.document.domain.DocumentChunker;
import com.workmind.document.infrastructure.DocumentRepository;
import com.workmind.document.infrastructure.DocumentStorage;
import com.workmind.knowledge.application.DocumentEmbeddingService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private static final int MAX_PAGES = 200;

    private final DocumentRepository documentRepository;
    private final DocumentStorage documentStorage;
    private final DocumentChunker chunker;
    private final DocumentEmbeddingService documentEmbeddingService;
    private final long maxFileSize;
    private final boolean uploadEnabled;

    public DocumentIngestionService(
            DocumentRepository documentRepository,
            DocumentStorage documentStorage,
            DocumentChunker chunker,
            DocumentEmbeddingService documentEmbeddingService,
            @Value("${workmind.documents.max-file-size:10485760}") long maxFileSize,
            @Value("${workmind.documents.upload-enabled:false}") boolean uploadEnabled) {
        this.documentRepository = documentRepository;
        this.documentStorage = documentStorage;
        this.chunker = chunker;
        this.documentEmbeddingService = documentEmbeddingService;
        this.maxFileSize = maxFileSize;
        this.uploadEnabled = uploadEnabled;
    }

    public DocumentUploadResponse ingest(MultipartFile file, UUID organizationId, UUID userId) {
        if (!uploadEnabled) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document upload is not enabled.");
        }
        validate(file);
        UUID id = UUID.randomUUID();
        String filename = sanitizeFilename(file.getOriginalFilename());
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded file could not be read.");
        }

        List<DocumentRepository.ChunkRecord> chunks;
        int pageCount;
        try (PDDocument pdf = Loader.loadPDF(bytes)) {
            pageCount = pdf.getNumberOfPages();
            if (pageCount < 1 || pageCount > MAX_PAGES) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF must contain between 1 and 200 pages.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            chunks = new ArrayList<>();
            for (int page = 1; page <= pageCount; page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String text = stripper.getText(pdf);
                for (String chunk : chunker.chunk(text)) {
                    chunks.add(new DocumentRepository.ChunkRecord(page, chunk));
                }
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded file is not a readable PDF.");
        }

        if (chunks.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No extractable text was found in the PDF.");
        }

        String storedPath = documentStorage.store(id, bytes);
        try {
            documentRepository.save(id, organizationId, userId, filename, storedPath, pageCount, chunks, OffsetDateTime.now());
        } catch (RuntimeException exception) {
            documentStorage.delete(id);
            throw exception;
        }

        String status;
        try {
            documentEmbeddingService.index(id, organizationId, filename, chunks);
            documentRepository.updateStatus(id, "INDEXED", OffsetDateTime.now());
            status = "INDEXED";
        } catch (RuntimeException exception) {
            documentRepository.updateStatus(id, "EMBEDDING_FAILED", null);
            status = "EMBEDDING_FAILED";
        }
        return new DocumentUploadResponse(id, filename, pageCount, chunks.size(), status);
    }

    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty PDF file is required.");
        }
        if (file.getSize() > maxFileSize) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "PDF exceeds the 10 MB upload limit.");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are supported.");
        }
        try (var inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(5);
            if (header.length != 5 || header[0] != '%' || header[1] != 'P' || header[2] != 'D'
                    || header[3] != 'F' || header[4] != '-') {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only valid PDF files are supported.");
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The uploaded file could not be read.");
        }
    }

    private String sanitizeFilename(String originalFilename) {
        String candidate = originalFilename == null ? "document.pdf" : originalFilename.replace('\\', '/');
        candidate = candidate.substring(candidate.lastIndexOf('/') + 1).replaceAll("[^a-zA-Z0-9._-]", "_");
        if (candidate.isBlank() || candidate.length() > 180) {
            return "document.pdf";
        }
        return candidate;
    }
}
