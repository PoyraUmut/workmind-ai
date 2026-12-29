CREATE TABLE conversations (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    created_by UUID NOT NULL REFERENCES app_users(id),
    title VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_conversations_owner_updated
    ON conversations (organization_id, created_by, updated_at DESC);

CREATE TABLE conversation_messages (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ASSISTANT')),
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_conversation_messages_order
    ON conversation_messages (conversation_id, created_at, id);

CREATE TABLE message_citations (
    id UUID PRIMARY KEY,
    message_id UUID NOT NULL REFERENCES conversation_messages(id) ON DELETE CASCADE,
    source_id VARCHAR(10) NOT NULL,
    document_id UUID NOT NULL REFERENCES documents(id),
    filename VARCHAR(255) NOT NULL,
    page_number INTEGER NOT NULL CHECK (page_number >= 0)
);

CREATE INDEX idx_message_citations_message ON message_citations(message_id);
