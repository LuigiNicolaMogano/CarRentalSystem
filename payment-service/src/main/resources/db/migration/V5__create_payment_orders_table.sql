CREATE SEQUENCE IF NOT EXISTS payment_orders_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE payment_orders
(
    id              BIGINT                      NOT NULL,
    status          VARCHAR(255),
    amount          DECIMAL                     NOT NULL,
    currency        VARCHAR(255)                NOT NULL,
    reservation_id  BIGINT                      NOT NULL,
    customer_id     BIGINT                      NOT NULL,
    paypal_order_id VARCHAR(255),
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_payment_orders PRIMARY KEY (id)
);

ALTER TABLE payment_orders
    ADD CONSTRAINT check_payment_orders_status
        CHECK (payment_orders.status IN ('CREATED', 'PENDING', 'CANCELLED', 'PAID', 'COMPLETED'));
