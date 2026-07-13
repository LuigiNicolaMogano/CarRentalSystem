
DROP TABLE IF EXISTS payment_orders;
DROP TABLE IF EXISTS paypal_outbox_events;
DROP SEQUENCE IF EXISTS payment_orders_seq;
DROP SEQUENCE IF EXISTS paypal_outbox_events_seq;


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

ALTER TABLE payment_orders
    ADD COLUMN approval_payment_url VARCHAR(255);

CREATE SEQUENCE IF NOT EXISTS paypal_outbox_events_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE paypal_outbox_events
(
    id           BIGINT       NOT NULL,
    paypal_token VARCHAR(255) NOT NULL,
    payer_id     VARCHAR(255) NOT NULL,
    created_at   TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_paypal_outbox_events PRIMARY KEY (id)
);

-- Payments
INSERT INTO payment_orders (id, status, amount, currency, reservation_id, customer_id, paypal_order_id, created_at, updated_at, approval_payment_url)
SELECT * FROM (
                  VALUES

                      (1, 'PENDING', 150.00, 'EUR', 2, 4, 'PAYPAL001',  '2025-03-28 11:00:00'::timestamp, NULL, NULL),
                      (2, 'PAID',    20.00,  'EUR', 5, 4, 'PAYPAL002',  '2025-04-12 10:00:00'::timestamp, '2025-04-23 13:00:00'::timestamp, NULL),
                      (3, 'CREATED', 15.00,  'EUR', 1, 1, 'PAYPAL003',  '2025-03-25 09:00:00'::timestamp, NULL, NULL)
              ) AS new_data(id, status, amount, currency, reservation_id, customer_id, paypal_order_id, created_at, updated_at, approval_payment_url)
WHERE NOT EXISTS (SELECT 1 FROM payment_orders WHERE payment_orders.id = new_data.id);
SELECT setval('payment_orders_seq', (SELECT MAX(id) FROM payment_orders));