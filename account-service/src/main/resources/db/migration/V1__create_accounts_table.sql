CREATE TABLE IF NOT EXISTS accounts (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    account_type   VARCHAR(50) NOT NULL,
    balance        NUMERIC(19,4) NOT NULL DEFAULT 0,
    currency       VARCHAR(3) NOT NULL DEFAULT 'INR',
    status         VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_accounts_user_id
    ON accounts(user_id);

CREATE INDEX IF NOT EXISTS idx_accounts_account_number
    ON accounts(account_number);

CREATE INDEX IF NOT EXISTS idx_accounts_status
    ON accounts(status);