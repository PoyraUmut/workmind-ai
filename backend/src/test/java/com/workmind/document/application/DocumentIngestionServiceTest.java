package com.workmind.document.application;

import com.workmind.document.domain.DocumentChunker;
import com.workmind.document.infrastructure.DocumentRepository;
import com.workmind.document.infrastructure.DocumentStorage;
import com.workmind.knowledge.application.DocumentEmbeddingService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentIngestionServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentStorage documentStorage;

    @Mock
    private DocumentEmbeddingService documentEmbeddingService;

    @Test
    void extractsPageAwareTextPersistsChunksAndIndexesTheDocument() throws IOException {
        UUID organizationId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        byte[] pdf = createPdf("Annual leave entitlement is 20 days.");
        MockMultipartFile file = new MockMultipartFile(
                "file", "policy.pdf", "application/pdf", pdf);
        when(documentStorage.store(any(UUID.class), any(byte[].class))).thenReturn("/tmp/policy.pdf");

        DocumentIngestionService service = new DocumentIngestionService(
                documentRepository, documentStorage, new DocumentChunker(), documentEmbeddingService,
                10_485_760, true);

        var response = service.ingest(file, organizationId, userId);

        assertThat(response.filename()).isEqualTo("policy.pdf");
        assertThat(response.pageCount()).isEqualTo(1);
        assertThat(response.chunkCount()).isEqualTo(1);
        assertThat(response.status()).isEqualTo("INDEXED");
        verify(documentRepository).save(
                any(UUID.class), eq(organizationId), eq(userId), eq("policy.pdf"), eq("/tmp/policy.pdf"),
                eq(1), argThat(chunks -> chunks.size() == 1
                        && chunks.getFirst().pageNumber() == 1
                        && chunks.getFirst().content().contains("Annual leave entitlement is 20 days.")),
                any(OffsetDateTime.class));
        verify(documentEmbeddingService).index(
                any(UUID.class), eq(organizationId), eq("policy.pdf"),
                argThat(chunks -> chunks.size() == 1 && chunks.getFirst().pageNumber() == 1));
        verify(documentRepository).updateStatus(any(UUID.class), eq("INDEXED"), any(OffsetDateTime.class));
    }

    @Test
    void rejectsUploadWhenFeatureIsDisabled() {
        DocumentIngestionService service = new DocumentIngestionService(
                documentRepository, documentStorage, new DocumentChunker(), documentEmbeddingService,
                10_485_760, false);
        MockMultipartFile file = new MockMultipartFile(
                "file", "policy.pdf", "application/pdf", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service.ingest(file, UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(documentRepository, documentStorage, documentEmbeddingService);
    }

    private byte[] createPdf(String text) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                stream.newLineAtOffset(50, 700);
                stream.showText(text);
                stream.endText();
            }
            document.save(output);
            return output.toByteArray();
        }
    }
}
