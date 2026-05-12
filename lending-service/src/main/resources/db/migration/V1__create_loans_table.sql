CREATE TABLE IF NOT EXISTS loan_applications (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL,
    loan_amount      NUMERIC(19,4) NOT NULL,
    tenure_months    INTEGER NOT NULL,
    interest_rate    NUMERIC(5,2) DEFAULT 12.00,
    monthly_emi      NUMERIC(19,4),
    status           VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    purpose          VARCHAR(500),
    rejection_reason VARCHAR(500),
    applied_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_at      TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_loans_user_id
    ON loan_applications(user_id);
CREATE INDEX IF NOT EXISTS idx_loans_status
    ON loan_applications(status);