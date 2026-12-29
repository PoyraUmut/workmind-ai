package com.workmind.chat.infrastructure;

import com.workmind.chat.api.ChatResponse;
import com.workmind.chat.api.ConversationMessageResponse;
import com.workmind.chat.api.ConversationSummary;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class ConversationRepository {

    private final JdbcTemplate jdbcTemplate;

    public ConversationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public UUID createOrValidate(UUID requestedId, UUID organizationId, UUID userId, String firstMessage) {
        OffsetDateTime now = OffsetDateTime.now();
        if (requestedId == null) {
            UUID id = UUID.randomUUID();
            String title = firstMessage.strip().replaceAll("\\s+", " ");
            if (title.length() > 117) {
                title = title.substring(0, 117) + "...";
            }
            jdbcTemplate.update("""
                    INSERT INTO conversations (id, organization_id, created_by, title, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, organizationId, userId, title, now, now);
            return id;
        }
        int updated = jdbcTemplate.update("""
                UPDATE conversations SET updated_at = ?
                WHERE id = ? AND organization_id = ? AND created_by = ?
                """, now, requestedId, organizationId, userId);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation was not found.");
        }
        return requestedId;
    }

    @Transactional
    public UUID saveMessage(UUID conversationId, String role, String content, List<ChatResponse.Citation> citations) {
        UUID messageId = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO conversation_messages (id, conversation_id, role, content, created_at)
                VALUES (?, ?, ?, ?, ?)
                """, messageId, conversationId, role, content, OffsetDateTime.now());
        for (ChatResponse.Citation citation : citations) {
            jdbcTemplate.update("""
                    INSERT INTO message_citations (id, message_id, source_id, document_id, filename, page_number)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), messageId, citation.sourceId(), citation.documentId(),
                    citation.filename(), citation.pageNumber());
        }
        return messageId;
    }

    public List<ContextMessage> findRecentContext(UUID conversationId, int limit) {
        return jdbcTemplate.query("""
                SELECT role, content
                FROM conversation_messages
                WHERE conversation_id = ?
                ORDER BY created_at DESC, id DESC
                LIMIT ?
                """, (rs, row) -> new ContextMessage(rs.getString("role"), rs.getString("content")),
                conversationId, Math.max(1, Math.min(limit, 20)))
                .stream()
                .sorted(java.util.Comparator.comparing(ContextMessage::role).thenComparing(ContextMessage::content))
                .toList();
    }

    public List<ConversationSummary> findAll(UUID organizationId, UUID userId) {
        return jdbcTemplate.query("""
                SELECT id, title, created_at, updated_at
                FROM conversations
                WHERE organization_id = ? AND created_by = ?
                ORDER BY updated_at DESC
                LIMIT 100
                """, (rs, row) -> new ConversationSummary(
                rs.getObject("id", UUID.class), rs.getString("title"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
        ), organizationId, userId);
    }

    public List<ConversationMessageResponse> findMessages(UUID conversationId, UUID organizationId, UUID userId) {
        Integer owned = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM conversations
                WHERE id = ? AND organization_id = ? AND created_by = ?
                """, Integer.class, conversationId, organizationId, userId);
        if (owned == null || owned == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation was not found.");
        }
        List<MessageRow> rows = jdbcTemplate.query("""
                SELECT id, role, content, created_at
                FROM conversation_messages
                WHERE conversation_id = ?
                ORDER BY created_at, id
                """, (rs, row) -> new MessageRow(
                rs.getObject("id", UUID.class), rs.getString("role"), rs.getString("content"),
                rs.getObject("created_at", OffsetDateTime.class)
        ), conversationId);

        Map<UUID, List<ChatResponse.Citation>> citations = new LinkedHashMap<>();
        jdbcTemplate.query("""
                SELECT mc.message_id, mc.source_id, mc.document_id, mc.filename, mc.page_number
                FROM message_citations mc
                JOIN conversation_messages cm ON cm.id = mc.message_id
                WHERE cm.conversation_id = ?
                ORDER BY cm.created_at, cm.id, mc.source_id
                """, rs -> {
            UUID messageId = rs.getObject("message_id", UUID.class);
            citations.computeIfAbsent(messageId, ignored -> new ArrayList<>()).add(
                    new ChatResponse.Citation(rs.getString("source_id"),
                            rs.getObject("document_id", UUID.class), rs.getString("filename"), rs.getInt("page_number"))
            );
        }, conversationId);

        return rows.stream().map(row -> new ConversationMessageResponse(
                row.id(), row.role(), row.content(), row.createdAt(), citations.getOrDefault(row.id(), List.of())
        )).toList();
    }

    public record ContextMessage(String role, String content) {
    }

    private record MessageRow(UUID id, String role, String content, OffsetDateTime createdAt) {
    }
}
