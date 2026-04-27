CREATE TABLE vouchers (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL,
    voucher_date DATE NOT NULL,
    voucher_type VARCHAR(50) NOT NULL,
    reference_no VARCHAR(100),
    narration TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_voucher_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id)
        ON DELETE CASCADE
);

CREATE TABLE voucher_lines (
    id BIGSERIAL PRIMARY KEY,
    voucher_id BIGINT NOT NULL,
    ledger_id BIGINT NOT NULL,
    debit_amount NUMERIC(15,2) DEFAULT 0,
    credit_amount NUMERIC(15,2) DEFAULT 0,

    CONSTRAINT fk_voucher_line_voucher
        FOREIGN KEY (voucher_id)
        REFERENCES vouchers(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_voucher_line_ledger
        FOREIGN KEY (ledger_id)
        REFERENCES ledgers(id)
        ON DELETE RESTRICT
);
