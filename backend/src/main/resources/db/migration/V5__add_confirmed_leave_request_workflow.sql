CREATE TABLE leave_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    requested_by UUID NOT NULL REFERENCES app_users(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('SUBMITTED', 'APPROVED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (end_date >= start_date)
);

CREATE INDEX idx_leave_requests_employee
    ON leave_requests (organization_id, requested_by, created_at DESC);

CREATE TABLE pending_leave_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    requested_by UUID NOT NULL REFERENCES app_users(id),
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('AWAITING_CONFIRMATION', 'CONFIRMED', 'CANCELLED')),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ,
    leave_request_id UUID UNIQUE REFERENCES leave_requests(id),
    CHECK (end_date >= start_date)
);

CREATE INDEX idx_pending_leave_requests_owner
    ON pending_leave_requests (organization_id, requested_by, status, expires_at);
CREATE INDEX idx_pending_leave_requests_conversation
    ON pending_leave_requests (conversation_id, created_at DESC);
