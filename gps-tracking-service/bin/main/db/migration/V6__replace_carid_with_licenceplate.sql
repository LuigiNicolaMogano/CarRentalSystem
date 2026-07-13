-- Migration V6: Replace car_id with licence_plate (Simplified version)

-- Step 1: Add new licence_plate column to both tables
ALTER TABLE tracking_status ADD COLUMN licence_plate VARCHAR(20);
ALTER TABLE gps_data ADD COLUMN licence_plate VARCHAR(20);

-- Step 2: Clear existing test data (since we only have test data from V1)
DELETE FROM gps_data;
DELETE FROM tracking_status;

-- Step 3: Remove foreign key constraint
ALTER TABLE gps_data DROP CONSTRAINT IF EXISTS fk_tracking_status;

-- Step 4: Drop old car_id columns
ALTER TABLE tracking_status DROP COLUMN car_id;
ALTER TABLE gps_data DROP COLUMN car_id;

-- Step 5: Set licence_plate as NOT NULL and add new primary key
ALTER TABLE tracking_status ALTER COLUMN licence_plate SET NOT NULL;
ALTER TABLE tracking_status ADD CONSTRAINT pk_tracking_status PRIMARY KEY (licence_plate);

ALTER TABLE gps_data ALTER COLUMN licence_plate SET NOT NULL;

-- Step 6: Add new foreign key constraint
ALTER TABLE gps_data ADD CONSTRAINT fk_tracking_status_licence_plate
    FOREIGN KEY (licence_plate)
        REFERENCES tracking_status(licence_plate)
        ON DELETE CASCADE;

-- Step 7: Insert new test data with licence plates
INSERT INTO tracking_status (licence_plate, tracking) VALUES ('AB000CD', TRUE);
INSERT INTO gps_data (licence_plate, timestamp, latitude, longitude)
VALUES ('AB000CD', NOW(), 45.12345, 7.12345);
