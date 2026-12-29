CREATE UNIQUE INDEX uq_pending_leave_draft_active
    ON pending_leave_requests (
        organization_id,
        requested_by,
        conversation_id,
        start_date,
        end_date,
        reason
    )
    WHERE status = 'AWAITING_CONFIRMATION';
