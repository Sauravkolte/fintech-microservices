CREATE TABLE IF NOT EXISTS transactions (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key        VARCHAR(255) NOT NULL UNIQUE,
    source_account_id      UUID NOT NULL,
    destination_account_id UUID NOT NULL,
    amount                 NUMERIC(19,4) NOT NULL,
    currency               VARCHAR(3) NOT NULL DEFAULT 'INR',
    status                 VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    description            VARCHAR(500),
    failure_reason         VARCHAR(500),
    initiated_by           UUID,
    created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at           TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_txn_idempotency_key
    ON transactions(idempotency_key);

CREATE INDEX IF NOT EXISTS idx_txn_source_account
    ON transactions(source_account_id);

CREATE INDEX IF NOT EXISTS idx_txn_destination_account
    ON transactions(destination_account_id);

CREATE INDEX IF NOT EXISTS idx_txn_initiated_by
    ON transactions(initiated_by);