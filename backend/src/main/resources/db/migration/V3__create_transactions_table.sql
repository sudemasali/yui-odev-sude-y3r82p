CREATE TABLE transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_number UUID NOT NULL UNIQUE,
    source_account_id BIGINT,
    target_account_id BIGINT,
    amount NUMERIC(19,2) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    failure_reason VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_transactions_source
        FOREIGN KEY (source_account_id) REFERENCES accounts(id),

    CONSTRAINT fk_transactions_target
        FOREIGN KEY (target_account_id) REFERENCES accounts(id),

    CONSTRAINT chk_transactions_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transactions_type
        CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),

    CONSTRAINT chk_transactions_status
        CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED')),

    CONSTRAINT chk_transactions_accounts
        CHECK (
            (type = 'DEPOSIT'
                AND source_account_id IS NULL
                AND target_account_id IS NOT NULL)
            OR
            (type = 'WITHDRAWAL'
                AND source_account_id IS NOT NULL
                AND target_account_id IS NULL)
            OR
            (type = 'TRANSFER'
                AND source_account_id IS NOT NULL
                AND target_account_id IS NOT NULL
                AND source_account_id <> target_account_id)
        ),

    CONSTRAINT chk_transactions_completion
        CHECK (
            (status = 'PENDING'
                AND completed_at IS NULL
                AND failure_reason IS NULL)
            OR
            (status = 'SUCCESS'
                AND completed_at IS NOT NULL
                AND failure_reason IS NULL)
            OR
            (status = 'FAILED'
                AND completed_at IS NOT NULL
                AND failure_reason IS NOT NULL)
        )
);

CREATE INDEX idx_transactions_source_date
    ON transactions(source_account_id, created_at DESC);

CREATE INDEX idx_transactions_target_date
    ON transactions(target_account_id, created_at DESC);

CREATE INDEX idx_transactions_created_at
    ON transactions(created_at DESC);