CREATE TABLE ledgers (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL,
    parent_id BIGINT,
    opening_balance NUMERIC(15,2) DEFAULT 0,
    is_debit BOOLEAN DEFAULT TRUE,
    gst_applicable BOOLEAN DEFAULT FALSE,
    gst_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ledger_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_ledger_parent
        FOREIGN KEY (parent_id)
        REFERENCES ledgers(id)
        ON DELETE SET NULL
);