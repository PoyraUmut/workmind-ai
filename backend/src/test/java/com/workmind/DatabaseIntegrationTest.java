package com.workmind;

import com.workmind.document.infrastructure.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class DatabaseIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:pg17")
            .withDatabaseName("workmind")
            .withUsername("workmind")
            .withPassword("integration-test-password");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DocumentRepository documentRepository;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void appliesMigrationsAndInitializesPgVectorStore() {
        Boolean documentsTableExists = jdbcTemplate.queryForObject(
                "SELECT to_regclass('public.documents') IS NOT NULL",
                Boolean.class
        );
        Boolean usersTableExists = jdbcTemplate.queryForObject(
                "SELECT to_regclass('public.app_users') IS NOT NULL",
                Boolean.class
        );
        Boolean vectorStoreExists = jdbcTemplate.queryForObject(
                "SELECT to_regclass('public.vector_store') IS NOT NULL",
                Boolean.class
        );
        Boolean vectorExtensionExists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM pg_extension WHERE extname = 'vector')",
                Boolean.class
        );

        assertThat(documentsTableExists).isTrue();
        assertThat(usersTableExists).isTrue();
        assertThat(vectorStoreExists).isTrue();
        assertThat(vectorExtensionExists).isTrue();
    }

    @Test
    void persistsDocumentChunksWithOrganizationOwnership() {
        UUID organizationId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO organizations (id, name, created_at) VALUES (?, ?, ?)",
                organizationId, "Integration Test Org", OffsetDateTime.now()
        );
        jdbcTemplate.update("""
                INSERT INTO app_users (id, organization_id, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'OWNER', ?)
                """,
                userId, organizationId, "Test Owner", userId + "@example.test", "test-hash", OffsetDateTime.now()
        );

        documentRepository.save(
                documentId,
                organizationId,
                userId,
                "policy.pdf",
                "/tmp/policy.pdf",
                1,
                List.of(new DocumentRepository.ChunkRecord(1, "Annual leave policy")),
                OffsetDateTime.now()
        );
        documentRepository.updateStatus(documentId, "INDEXED", OffsetDateTime.now());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT organization_id FROM documents WHERE id = ?",
                UUID.class,
                documentId
        )).isEqualTo(organizationId);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM document_chunks WHERE document_id = ?",
                Integer.class,
                documentId
        )).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM documents WHERE id = ?",
                String.class,
                documentId
        )).isEqualTo("INDEXED");
    }
}
