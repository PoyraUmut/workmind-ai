package com.workmind.document.api;

import com.workmind.document.application.DocumentIngestionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentIngestionService documentIngestionService;

    public DocumentController(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentUploadResponse upload(@RequestPart("file") @NotNull MultipartFile file,
                                         @AuthenticationPrincipal Jwt jwt) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty PDF file is required.");
        }
        return documentIngestionService.ingest(
                file,
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }

    public record DocumentUploadResponse(UUID id, String filename, int pageCount, int chunkCount, String status) {
    }
}
