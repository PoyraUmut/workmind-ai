CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_app_users_organization_id ON app_users(organization_id);

ALTER TABLE documents
    ADD COLUMN organization_id UUID REFERENCES organizations(id),
    ADD COLUMN uploaded_by UUID REFERENCES app_users(id);

CREATE INDEX idx_documents_organization_id ON documents(organization_id);
