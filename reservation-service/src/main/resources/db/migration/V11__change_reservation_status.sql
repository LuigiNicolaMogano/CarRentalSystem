ALTER TABLE reservation
    DROP CONSTRAINT IF EXISTS check_reservation_status;

ALTER TABLE reservation
    ADD CONSTRAINT check_reservation_status
        CHECK (status IN ('CREATED', 'DELIVERABLE', 'PICKED_UP', 'RETURNED', 'CANCELLED'));