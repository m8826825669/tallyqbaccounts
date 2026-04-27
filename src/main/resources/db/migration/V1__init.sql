 CREATE TABLE companies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    gst_number VARCHAR(20),
    state_code VARCHAR(5),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);