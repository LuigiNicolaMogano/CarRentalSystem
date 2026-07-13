CREATE SEQUENCE IF NOT EXISTS reservation_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE reservation
(
    id          BIGINT      NOT NULL,
    customer_id BIGINT      NOT NULL,
    vehicle_id  BIGINT      NOT NULL,
    start_date  TIMESTAMP   NOT NULL,
    end_date    TIMESTAMP   NOT NULL,
    status      VARCHAR(50) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_reservation PRIMARY KEY (id)
);

ALTER TABLE reservation
    ADD CONSTRAINT FK_RESERVATION_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE reservation
    ADD CONSTRAINT check_reservation_status
        CHECK (reservation.status IN ('CREATED', 'PICKED_UP', 'RETURNED', 'CANCELLED'));

-- Trigger to automatically update updated_at
CREATE OR REPLACE FUNCTION set_updated_at_timestamp()
RETURNS TRIGGER AS $$
BEGIN
   NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_set_updated_at
    BEFORE UPDATE ON reservation
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at_timestamp();