package com.workmind.knowledge.application;

import com.workmind.document.application.DocumentIngestionService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = "workmind.documents.upload-enabled=true")
@Import(PgVectorIngestionIntegrationTest.DeterministicEmbeddingConfiguration.class)
class PgVectorIngestionIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:pg17")
            .withDatabaseName("workmind_vector_test")
            .withUsername("workmind")
            .withPassword("vector-test-password");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DocumentIngestionService documentIngestionService;

    @Autowired
    private KnowledgeSearchService knowledgeSearchService;

    @Autowired
    private VectorStore vectorStore;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("workmind.documents.storage-location",
                () -> "target/pgvector-integration-documents");
    }

    @Test
    void ingestsPdfEmbedsItInPgVectorAndRetrievesOnlyWithinTheOwningOrganization() throws IOException {
        UUID firstOrganizationId = createOrganization("First Synthetic Company");
        UUID firstUserId = createOwner(firstOrganizationId);
        UUID secondOrganizationId = createOrganization("Second Synthetic Company");
        UUID secondUserId = createOwner(secondOrganizationId);

        var firstUpload = documentIngestionService.ingest(
                pdfUpload("annual-leave.pdf",
                        "Annual leave policy. Full-time employees receive 20 paid annual leave days per calendar year."),
                firstOrganizationId, firstUserId);
        var secondUpload = documentIngestionService.ingest(
                pdfUpload("compensation-policy.pdf",
                        "Compensation policy. Employees receive an annual performance bonus based on role and results."),
                secondOrganizationId, secondUserId);

        assertThat(firstUpload.status()).isEqualTo("INDEXED");
        assertThat(secondUpload.status()).isEqualTo("INDEXED");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vector_store", Integer.class)).isEqualTo(2);
        String firstVectorMetadata = jdbcTemplate.queryForObject(
                "SELECT metadata::text FROM vector_store WHERE metadata ->> 'document_id' = ?",
                String.class, firstUpload.id().toString());
        assertThat(firstVectorMetadata).contains(firstOrganizationId.toString());
        assertThat(vectorStore.similaritySearch(SearchRequest.builder()
                .query("annual leave policy full-time employees receive 20 paid annual leave days per calendar year")
                .topK(5)
                .build())).isNotEmpty();

        var firstOrganizationResults = knowledgeSearchService.searchWithinOrganization(
                firstOrganizationId, "annual leave policy full-time employees receive 20 paid annual leave days per calendar year", 5);
        var secondOrganizationResults = knowledgeSearchService.searchWithinOrganization(
                secondOrganizationId, "compensation policy employees receive an annual performance bonus based on role and results", 5);
        var crossOrganizationResults = knowledgeSearchService.searchWithinOrganization(
                firstOrganizationId, "compensation policy employees receive an annual performance bonus based on role and results", 5);

        assertThat(firstOrganizationResults)
                .anySatisfy(source -> {
                    assertThat(source.documentId()).isEqualTo(firstUpload.id().toString());
                    assertThat(source.filename()).isEqualTo("annual-leave.pdf");
                    assertThat(source.pageNumber()).isEqualTo(1);
                    assertThat(source.content()).contains("20 paid annual leave days");
                });
        assertThat(secondOrganizationResults)
                .anySatisfy(source -> {
                    assertThat(source.documentId()).isEqualTo(secondUpload.id().toString());
                    assertThat(source.filename()).isEqualTo("compensation-policy.pdf");
                });
        assertThat(crossOrganizationResults)
                .noneSatisfy(source -> assertThat(source.documentId()).isEqualTo(secondUpload.id().toString()));
    }

    private UUID createOrganization(String name) {
        UUID organizationId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO organizations (id, name, created_at) VALUES (?, ?, ?)",
                organizationId, name, OffsetDateTime.now());
        return organizationId;
    }

    private UUID createOwner(UUID organizationId) {
        UUID userId = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO app_users (id, organization_id, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'OWNER', ?)
                """, userId, organizationId, "Integration Owner",
                userId + "@example.test", "integration-only-password-hash", OffsetDateTime.now());
        return userId;
    }

    private MockMultipartFile pdfUpload(String filename, String text) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                stream.newLineAtOffset(40, 700);
                stream.showText(text);
                stream.endText();
            }
            document.save(output);
            return new MockMultipartFile("file", filename, "application/pdf", output.toByteArray());
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class DeterministicEmbeddingConfiguration {

        @Bean
        @Primary
        EmbeddingModel deterministicEmbeddingModel() {
            return new EmbeddingModel() {
                @Override
                public EmbeddingResponse call(EmbeddingRequest request) {
                    List<Embedding> embeddings = new ArrayList<>();
                    for (int index = 0; index < request.getInstructions().size(); index++) {
                        embeddings.add(new Embedding(vectorize(request.getInstructions().get(index)), index));
                    }
                    return new EmbeddingResponse(embeddings);
                }

                @Override
                public float[] embed(Document document) {
                    return vectorize(document.getText());
                }

                @Override
                public int dimensions() {
                    return 1536;
                }
            };
        }

        private static float[] vectorize(String text) {
            float[] vector = new float[1536];
            String[] tokens = text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+");
            for (String token : tokens) {
                if (!token.isBlank()) {
                    vector[Math.floorMod(token.hashCode(), vector.length)] += 1.0f;
                }
            }
            double norm = 0;
            for (float value : vector) {
                norm += value * value;
            }
            if (norm > 0) {
                float scale = (float) (1.0 / Math.sqrt(norm));
                for (int index = 0; index < vector.length; index++) {
                    vector[index] *= scale;
                }
            }
            return vector;
        }
    }
}
