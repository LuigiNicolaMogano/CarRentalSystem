ALTER TABLE users
    ADD COLUMN department VARCHAR(255);

ALTER TABLE users
DROP CONSTRAINT IF EXISTS check_user_role;

ALTER TABLE users
    ADD CONSTRAINT check_user_role
        CHECK (role IN ('CUSTOMER', 'STAFF', 'FLEET_MANAGER', 'MANAGER'));
