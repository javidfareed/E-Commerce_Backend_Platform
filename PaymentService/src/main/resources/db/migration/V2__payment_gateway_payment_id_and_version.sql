-- Two new columns on the payment table.
-- gateway_payment_id: Razorpay's id of the payment (pay_...). We need it later, to give money back.
-- version: a counter that goes up by one on every update. It stops two updates from overwriting each other. Through reconciliation job or manual sync request.
-- Hibernate effectively performs optimistic locking
ALTER TABLE payment
    ADD COLUMN gateway_payment_id VARCHAR(100) NULL,
    ADD COLUMN version            BIGINT       NOT NULL DEFAULT 0;
