CREATE TABLE IF NOT EXISTS audit_logs (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(100) NOT NULL,
    entity_id  VARCHAR(255),
    user_id    VARCHAR(255),
    payload    TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_entity_id
    ON audit_logs(entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_user_id
    ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_event_type
    ON audit_logs(event_type);