package com.workmind;

import com.workmind.document.infrastructure.DocumentRepository;
import com.workmind.chat.api.ChatResponse;
import com.workmind.chat.infrastructure.ConversationRepository;
import com.workmind.tool.DocumentLibraryTools;
import com.workmind.tool.application.LeaveRequestWorkflowService;
import org.springframework.web.server.ResponseStatusException;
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
import java.time.LocalDate;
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

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private LeaveRequestWorkflowService leaveRequestWorkflowService;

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
        assertThat(new DocumentLibraryTools(organizationId, documentRepository)
                .listIndexedCompanyDocuments())
                .extracting("id")
                .containsExactly(documentId);
    }
    @Test
    void persistsConversationHistoryAndEnforcesUserOwnership() {
        UUID organizationId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        jdbcTemplate.update("INSERT INTO organizations (id, name, created_at) VALUES (?, ?, ?)",
                organizationId, "Conversation Test Org", now);
        jdbcTemplate.update("""
                INSERT INTO app_users (id, organization_id, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'OWNER', ?), (?, ?, ?, ?, ?, 'ADMIN', ?)
                """, ownerId, organizationId, "Owner", ownerId + "@example.test", "hash", now,
                otherUserId, organizationId, "Other User", otherUserId + "@example.test", "hash", now);
        documentRepository.save(documentId, organizationId, ownerId, "handbook.pdf", "/tmp/handbook.pdf",
                2, List.of(), now);

        UUID conversationId = conversationRepository.createOrValidate(
                null, organizationId, ownerId, "What is the leave policy?");
        conversationRepository.saveMessage(conversationId, "USER", "What is the leave policy?", List.of());
        conversationRepository.saveMessage(conversationId, "ASSISTANT", "See page 2 [S1].",
                List.of(new ChatResponse.Citation("S1", documentId, "handbook.pdf", 2)));

        assertThat(conversationRepository.findAll(organizationId, ownerId))
                .extracting("id")
                .containsExactly(conversationId);
        assertThat(conversationRepository.findMessages(conversationId, organizationId, ownerId))
                .hasSize(2)
                .satisfies(messages -> {
                    assertThat(messages.get(0).role()).isEqualTo("USER");
                    assertThat(messages.get(1).citations()).containsExactly(
                            new ChatResponse.Citation("S1", documentId, "handbook.pdf", 2));
                });
        assertThat(conversationRepository.findAll(organizationId, otherUserId)).isEmpty();
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                        conversationRepository.findMessages(conversationId, organizationId, otherUserId))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void leaveRequestIsOnlySubmittedAfterOwnerConfirmsAndConfirmationIsIdempotent() {
        UUID organizationId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        jdbcTemplate.update("INSERT INTO organizations (id, name, created_at) VALUES (?, ?, ?)",
                organizationId, "Leave Workflow Org", now);
        jdbcTemplate.update("""
                INSERT INTO app_users (id, organization_id, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'OWNER', ?), (?, ?, ?, ?, ?, 'ADMIN', ?)
                """, ownerId, organizationId, "Owner", ownerId + "@example.test", "hash", now,
                otherUserId, organizationId, "Other User", otherUserId + "@example.test", "hash", now);
        UUID conversationId = conversationRepository.createOrValidate(
                null, organizationId, ownerId, "Please prepare a leave request");

        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(2);
        var draft = leaveRequestWorkflowService.prepare(
                organizationId, ownerId, conversationId, start.toString(), end.toString(), "Family event");
        var repeatedDraft = leaveRequestWorkflowService.prepare(
                organizationId, ownerId, conversationId, start.toString(), end.toString(), "Family event");

        assertThat(repeatedDraft.id()).isEqualTo(draft.id());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pending_leave_requests", Integer.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM leave_requests", Integer.class)).isZero();
        assertThat(leaveRequestWorkflowService.findPending(organizationId, ownerId))
                .extracting("id")
                .containsExactly(draft.id());
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                        leaveRequestWorkflowService.confirm(draft.id(), organizationId, otherUserId))
                .isInstanceOf(ResponseStatusException.class);

        var submitted = leaveRequestWorkflowService.confirm(draft.id(), organizationId, ownerId);
        var repeatedConfirmation = leaveRequestWorkflowService.confirm(draft.id(), organizationId, ownerId);

        assertThat(submitted.status()).isEqualTo("SUBMITTED");
        assertThat(repeatedConfirmation.id()).isEqualTo(submitted.id());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM leave_requests", Integer.class)).isEqualTo(1);
        assertThat(leaveRequestWorkflowService.findPending(organizationId, ownerId)).isEmpty();
    }

}
