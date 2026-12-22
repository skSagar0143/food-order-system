ALTER TABLE payments
    ADD COLUMN refunded_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN last_reconciled_at TIMESTAMP(6) NULL;

CREATE TABLE payment_refunds (
    id VARCHAR(36) NOT NULL,
    payment_id VARCHAR(36) NOT NULL,
    gateway_refund_id VARCHAR(128),
    idempotency_key VARCHAR(100) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    reason VARCHAR(500),
    status VARCHAR(24) NOT NULL,
    gateway_payload JSON,
    created_by VARCHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_payment_refund_idempotency UNIQUE (idempotency_key),
    CONSTRAINT uk_payment_refund_gateway UNIQUE (gateway_refund_id),
    CONSTRAINT fk_payment_refund_payment FOREIGN KEY (payment_id) REFERENCES payments(id),
    CONSTRAINT fk_payment_refund_user FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_payment_refund_payment (payment_id, created_at),
    INDEX idx_payment_refund_status (status)
) ENGINE=InnoDB;
