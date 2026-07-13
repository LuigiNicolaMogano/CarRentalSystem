CREATE SEQUENCE IF NOT EXISTS paypal_outbox_events_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE paypal_outbox_events
(
    id           BIGINT       NOT NULL,
    paypal_token VARCHAR(255) NOT NULL,
    payer_id     VARCHAR(255) NOT NULL,
    created_at   TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_paypal_outbox_events PRIMARY KEY (id)
);