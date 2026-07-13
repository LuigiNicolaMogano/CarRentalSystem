CREATE SEQUENCE IF NOT EXISTS null_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users
(
    id                BIGINT           NOT NULL,
    role              VARCHAR(31),
    email             VARCHAR(1024)    NOT NULL,
    first_name        VARCHAR(255),
    last_name         VARCHAR(255),
    phone             VARCHAR(255),
    birth_date        date,
    preferences       VARCHAR(255),
    eligibility       BOOLEAN,
    reliability_score DOUBLE PRECISION,
    position          VARCHAR(255),
    hired_date        date,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

ALTER TABLE users
    ADD CONSTRAINT check_user_role
        CHECK (role IN ('CUSTOMER', 'STAFF', 'FLEET_MANAGER'));
