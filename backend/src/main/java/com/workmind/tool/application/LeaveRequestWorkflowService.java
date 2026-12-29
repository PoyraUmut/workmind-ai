package com.workmind.tool.application;

import com.workmind.tool.api.LeaveRequestResponse;
import com.workmind.tool.api.PendingLeaveRequestResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LeaveRequestWorkflowService {

    private final JdbcTemplate jdbcTemplate;

    public LeaveRequestWorkflowService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public PendingLeaveRequestResponse prepare(UUID organizationId, UUID userId, UUID conversationId,
                                               String startDateValue, String endDateValue, String reasonValue) {
        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(startDateValue);
            endDate = LocalDate.parse(endDateValue);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Leave dates must use YYYY-MM-DD format.");
        }
        String reason = reasonValue == null ? "" : reasonValue.strip();
        if (startDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Leave start date cannot be in the past.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Leave end date cannot be before its start date.");
        }
        if (reason.length() < 3 || reason.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Leave reason must contain 3 to 500 characters.");
        }

        OffsetDateTime now = OffsetDateTime.now();
        jdbcTemplate.update("""
                UPDATE pending_leave_requests
                SET status = 'CANCELLED'
                WHERE organization_id = ? AND requested_by = ? AND conversation_id = ?
                  AND start_date = ? AND end_date = ? AND reason = ?
                  AND status = 'AWAITING_CONFIRMATION' AND expires_at <= ?
                """, organizationId, userId, conversationId, startDate, endDate, reason, now);

        UUID id = UUID.randomUUID();
        OffsetDateTime expiresAt = now.plusMinutes(10);
        int inserted = jdbcTemplate.update("""
                INSERT INTO pending_leave_requests
                    (id, organization_id, requested_by, conversation_id, start_date, end_date,
                     reason, status, expires_at, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'AWAITING_CONFIRMATION', ?, ?)
                ON CONFLICT (organization_id, requested_by, conversation_id, start_date, end_date, reason)
                    WHERE status = 'AWAITING_CONFIRMATION'
                DO NOTHING
                """, id, organizationId, userId, conversationId, startDate, endDate, reason, expiresAt, now);
        if (inserted == 1) {
            return new PendingLeaveRequestResponse(
                    id, startDate, endDate, reason, expiresAt, "AWAITING_CONFIRMATION", null);
        }

        return jdbcTemplate.queryForObject("""
                SELECT id, start_date, end_date, reason, expires_at, status, leave_request_id
                FROM pending_leave_requests
                WHERE organization_id = ? AND requested_by = ? AND conversation_id = ?
                  AND start_date = ? AND end_date = ? AND reason = ?
                  AND status = 'AWAITING_CONFIRMATION' AND expires_at > ?
                """, (rs, row) -> new PendingLeaveRequestResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                rs.getString("reason"),
                rs.getObject("expires_at", OffsetDateTime.class),
                rs.getString("status"),
                rs.getObject("leave_request_id", UUID.class)
        ), organizationId, userId, conversationId, startDate, endDate, reason, now);
    }

    public List<PendingLeaveRequestResponse> findPending(UUID organizationId, UUID userId) {
        return jdbcTemplate.query("""
                SELECT id, start_date, end_date, reason, expires_at, status, leave_request_id
                FROM pending_leave_requests
                WHERE organization_id = ? AND requested_by = ?
                  AND status = 'AWAITING_CONFIRMATION' AND expires_at > ?
                ORDER BY created_at DESC
                """, (rs, row) -> new PendingLeaveRequestResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                rs.getString("reason"),
                rs.getObject("expires_at", OffsetDateTime.class),
                rs.getString("status"),
                rs.getObject("leave_request_id", UUID.class)
        ), organizationId, userId, OffsetDateTime.now());
    }

    public List<PendingLeaveRequestResponse> findPendingForConversation(UUID conversationId,
                                                                          UUID organizationId, UUID userId) {
        return jdbcTemplate.query("""
                SELECT id, start_date, end_date, reason, expires_at, status, leave_request_id
                FROM pending_leave_requests
                WHERE conversation_id = ? AND organization_id = ? AND requested_by = ?
                  AND status = 'AWAITING_CONFIRMATION' AND expires_at > ?
                ORDER BY created_at DESC
                """, (rs, row) -> new PendingLeaveRequestResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                rs.getString("reason"),
                rs.getObject("expires_at", OffsetDateTime.class),
                rs.getString("status"),
                rs.getObject("leave_request_id", UUID.class)
        ), conversationId, organizationId, userId, OffsetDateTime.now());
    }

    @Transactional
    public LeaveRequestResponse confirm(UUID pendingId, UUID organizationId, UUID userId) {
        PendingRow pending = jdbcTemplate.query("""
                SELECT id, start_date, end_date, reason, status, expires_at, leave_request_id
                FROM pending_leave_requests
                WHERE id = ? AND organization_id = ? AND requested_by = ?
                FOR UPDATE
                """, rs -> rs.next() ? new PendingRow(
                rs.getObject("id", UUID.class),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                rs.getString("reason"),
                rs.getString("status"),
                rs.getObject("expires_at", OffsetDateTime.class),
                rs.getObject("leave_request_id", UUID.class)
        ) : null, pendingId, organizationId, userId);
        if (pending == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending leave request was not found.");
        }
        if ("CONFIRMED".equals(pending.status())) {
            return findLeaveRequest(pending.leaveRequestId());
        }
        if (!"AWAITING_CONFIRMATION".equals(pending.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This leave request can no longer be confirmed.");
        }
        if (!pending.expiresAt().isAfter(OffsetDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "The confirmation window has expired.");
        }

        UUID leaveRequestId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        jdbcTemplate.update("""
                INSERT INTO leave_requests
                    (id, organization_id, requested_by, start_date, end_date, reason, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, 'SUBMITTED', ?)
                """, leaveRequestId, organizationId, userId, pending.startDate(), pending.endDate(),
                pending.reason(), now);
        jdbcTemplate.update("""
                UPDATE pending_leave_requests
                SET status = 'CONFIRMED', confirmed_at = ?, leave_request_id = ?
                WHERE id = ?
                """, now, leaveRequestId, pendingId);
        return new LeaveRequestResponse(leaveRequestId, pending.startDate(), pending.endDate(),
                pending.reason(), "SUBMITTED", now);
    }

    @Transactional
    public void cancel(UUID pendingId, UUID organizationId, UUID userId) {
        int updated = jdbcTemplate.update("""
                UPDATE pending_leave_requests
                SET status = 'CANCELLED'
                WHERE id = ? AND organization_id = ? AND requested_by = ?
                  AND status = 'AWAITING_CONFIRMATION'
                """, pendingId, organizationId, userId);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending leave request was not found.");
        }
    }

    private LeaveRequestResponse findLeaveRequest(UUID id) {
        return jdbcTemplate.queryForObject("""
                SELECT id, start_date, end_date, reason, status, created_at
                FROM leave_requests WHERE id = ?
                """, (rs, row) -> new LeaveRequestResponse(
                rs.getObject("id", UUID.class),
                rs.getObject("start_date", LocalDate.class),
                rs.getObject("end_date", LocalDate.class),
                rs.getString("reason"),
                rs.getString("status"),
                rs.getObject("created_at", OffsetDateTime.class)
        ), id);
    }

    private record PendingRow(UUID id, LocalDate startDate, LocalDate endDate, String reason, String status,
                              OffsetDateTime expiresAt, UUID leaveRequestId) {
    }
}
