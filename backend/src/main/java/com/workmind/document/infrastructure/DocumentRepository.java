package com.workmind.document.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public class DocumentRepository {

    private final JdbcTemplate jdbcTemplate;

    public DocumentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void save(UUID id, UUID organizationId, UUID userId, String filename, String storagePath, int pageCount,
                     List<ChunkRecord> chunks, OffsetDateTime createdAt) {
        jdbcTemplate.update("""
                INSERT INTO documents (id, organization_id, uploaded_by, filename, storage_path, page_count, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, 'PENDING_EMBEDDING', ?)
                """, id, organizationId, userId, filename, storagePath, pageCount, createdAt);
        for (int index = 0; index < chunks.size(); index++) {
            ChunkRecord chunk = chunks.get(index);
            jdbcTemplate.update("""
                    INSERT INTO document_chunks (document_id, chunk_index, page_number, content)
                    VALUES (?, ?, ?, ?)
                    """, id, index, chunk.pageNumber(), chunk.content());
        }
    }

    @Transactional
    public void updateStatus(UUID id, String status, OffsetDateTime indexedAt) {
        jdbcTemplate.update("UPDATE documents SET status = ?, indexed_at = ? WHERE id = ?",
                status, indexedAt, id);
    }

    public record ChunkRecord(int pageNumber, String content) {
    }
}
