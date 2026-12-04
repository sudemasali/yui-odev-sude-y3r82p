CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    balance NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_accounts_customer
       FOREIGN KEY (customer_id) REFERENCES customers(id),

    CONSTRAINT chk_accounts_balance
        CHECK (balance >= 0),
    
     CONSTRAINT chk_accounts_status
        CHECK (status IN ('ACTIVE', 'PASSIVE'))
);

CREATE INDEX idx_accounts_customer_id
    ON accounts(customer_id);

     







