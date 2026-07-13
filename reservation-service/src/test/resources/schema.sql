DROP TABLE IF EXISTS maintenance;
DROP TABLE IF EXISTS note;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS vehicle;
DROP TABLE IF EXISTS car_model CASCADE;
DROP SEQUENCE IF EXISTS maintenance_seq;
DROP SEQUENCE IF EXISTS note_seq;
DROP SEQUENCE IF EXISTS vehicle_seq;
DROP SEQUENCE IF EXISTS reservation_seq;
DROP SEQUENCE IF EXISTS car_model_seq;

CREATE SEQUENCE IF NOT EXISTS car_model_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS maintenance_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS note_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS vehicle_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE car_model
(
    id                   BIGINT           NOT NULL,
    brand                VARCHAR(255)     NOT NULL,
    model                VARCHAR(255)     NOT NULL,
    model_year           INTEGER          NOT NULL,
    segment              VARCHAR(255)     NOT NULL,
    door_number          INTEGER          NOT NULL,
    description          TEXT             NOT NULL DEFAULT '',
    image                TEXT,
    seating_capacity     INTEGER          NOT NULL,
    luggage_capacity     INTEGER          NOT NULL,
    category             VARCHAR(255)     NOT NULL,
    engine_type          VARCHAR(255)     NOT NULL,
    transmission_type    VARCHAR(255)     NOT NULL,
    drivetrain           VARCHAR(255)     NOT NULL,
    motor_displacement   INTEGER          NOT NULL,
    air_conditioning     BOOLEAN          NOT NULL,
    infotainment_options VARCHAR(255),
    safety_features      VARCHAR(255)     NOT NULL,
    daily_price          DOUBLE PRECISION NOT NULL,
    CONSTRAINT pk_car_model PRIMARY KEY (id)
);
--ALTER TABLE car_model
  --  ADD COLUMN image TEXT;

--ALTER TABLE car_model
  --  ADD COLUMN description TEXT NOT NULL DEFAULT '';

CREATE TABLE maintenance
(
    id          BIGINT       NOT NULL,
    status      VARCHAR(255) NOT NULL,
    start_date  date         NOT NULL,
    end_date    date,
    description VARCHAR(255) NOT NULL,
    vehicle_id  BIGINT       NOT NULL,
    CONSTRAINT pk_maintenance PRIMARY KEY (id)
);

CREATE TABLE note
(
    id         BIGINT                      NOT NULL,
    content    VARCHAR(255)                NOT NULL,
    author     VARCHAR(255)                NOT NULL,
    date       TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    vehicle_id BIGINT                      NOT NULL,
    CONSTRAINT pk_note PRIMARY KEY (id)
);

CREATE TABLE vehicle
(
    id                   BIGINT           NOT NULL,
    license_plate        VARCHAR(255)     NOT NULL,
    vin                  VARCHAR(255)     NOT NULL,
    availability         VARCHAR(255)     NOT NULL,
    kilometers_travelled INTEGER          NOT NULL,
    remaining_fuel       DOUBLE PRECISION NOT NULL,
    total_fuel           DOUBLE PRECISION NOT NULL,
    car_model_id         BIGINT           NOT NULL,
    CONSTRAINT pk_vehicle PRIMARY KEY (id)
);

ALTER TABLE maintenance
    ADD CONSTRAINT FK_MAINTENANCE_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE note
    ADD CONSTRAINT FK_NOTE_ON_VEHICLE FOREIGN KEY (vehicle_id) REFERENCES vehicle (id);

ALTER TABLE vehicle
    ADD CONSTRAINT FK_VEHICLE_ON_CAR_MODEL FOREIGN KEY (car_model_id) REFERENCES car_model (id);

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
        CHECK (status IN ('CREATED', 'DELIVERABLE', 'FLEET_MANAGER', 'RETURNED', 'CANCELLED'));

ALTER TABLE vehicle
    DROP COLUMN availability;

-- -- Conditional insert
-- Car models
INSERT INTO car_model(id, air_conditioning, brand, category, daily_price, description, door_number, drivetrain, engine_type, image, infotainment_options, luggage_capacity, model, model_year, motor_displacement, safety_features, seating_capacity, segment, transmission_type)
SELECT * FROM (
                  VALUES
                      (1, true, 'FIAT', 'economic', 23.0,
                       'Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.',
                       4, 'FWD', 'Petrol', 'car-1.jpg', 'Radio,USB', 3, 'Punto', 2015, 1600, 'airbag', 5, 'compact', 'Manual'),

                      (2, true, 'Toyota', 'sports', 35.0,
                       'Designed for explorers and families on the go, this vehicle merges style, innovation, and capability. From its spacious seating to its intelligent infotainment system, it’s engineered to make every journey effortless. Whether you''re navigating busy city roads or heading off the beaten path, this car’s dynamic performance and advanced features will keep you connected and in control.',
                       5, 'AWD', 'Diesel','car-2.jpg', 'Bluetooth,Radio,USB', 4, 'Corolla', 2018, 2000, 'ABS,Airbag', 5, 'compact', 'Automatic'),

                      (3, false, 'Ford', 'luxury', 55.0,
                       'This sleek and sophisticated muscle car is built for modern lifestyles, offering the ideal mix of comfort, functionality, and cutting-edge technology. With a spacious interior, innovative safety systems, and a responsive infotainment setup, it''s ready for anything – from weekday commutes to weekend getaways. Drive with confidence, style, and the latest in automotive technology.',
                       4, 'RWD', 'Petrol','car-3.jpg', 'Radio,Navigation', 5, 'Mustang', 2020, 5000, 'Airbag,Parking Sensors', 4, 'luxury', 'Manual'),

                      (4, true, 'BMW', 'sports', 75.0,
                       'Designed for modern families and adventurous drivers alike, this versatile SUV combines comfort, performance, and cutting-edge technology. With its spacious interior, advanced safety features, and seamless infotainment system, every journey feels smooth and connected. Whether you''re navigating city streets or exploring new landscapes, this model delivers reliability, style, and a driving experience you’ll love.',
                       2, 'RWD', 'Petrol','car-4.jpg', 'Bluetooth,Navigation,USB', 2, 'Z4', 2022, 3000, 'ABS,Airbag,Stability Control', 2, 'sports', 'Automatic'),

                      (5, true, 'Audi', 'luxury', 80.0,
                       'Perfectly blending luxury and practicality, this versatile SUV offers a superior driving experience for both city dwellers and adventure seekers. Its roomy interior, advanced tech features, and impressive safety ratings make it a perfect fit for families and individuals alike. Whether you’re on a long road trip or a quick errand, this SUV delivers efficiency and comfort every mile of the way.',
                       4, 'AWD', 'Diesel','car-1.jpg', 'Bluetooth,Navigation,USB', 4, 'A6', 2021, 3000, 'Airbag,ABS,Parking Sensors', 5, 'luxury', 'Automatic'),

                      (6, true, 'FIAT', 'economic', 28.0,
                       'With an eye for design and performance, this modern SUV is made for those who demand both style and substance. Its roomy cabin, powerful engine options, and seamless connectivity options provide the ultimate driving experience. Whether you''re cruising downtown or venturing off-road, this car guarantees a smooth, powerful, and connected ride.',
                       4, 'FWD', 'Hybrid','car-7.jpg', 'Bluetooth,USB,Radio', 3, 'Panda', 2019, 1500, 'Airbag,ABS', 5, 'compact', 'Automatic')
              ) AS new_data (id, air_conditioning, brand, category, daily_price, description, door_number, drivetrain, engine_type, image, infotainment_options, luggage_capacity, model, model_year, motor_displacement, safety_features, seating_capacity, segment, transmission_type)
WHERE NOT EXISTS (SELECT 1 FROM car_model WHERE car_model.id = new_data.id);
SELECT setval('car_model_seq', (SELECT MAX(id) FROM car_model));
-- Vehicles
INSERT INTO vehicle (id, kilometers_travelled, license_plate, remaining_fuel, total_fuel, vin, car_model_id)
SELECT * FROM (
                  VALUES
                      (1, 150, 'AB000CD', 5.0, 25.0,'1HGCM82633A123456', 1),
                      (2, 120, 'CD123EF', 7.5, 30.0, '2HGCM82633A654321', 2),
                      (3, 200, 'EF456GH', 3.0, 25.0,'3HGCM82633A234567', 3),
                      (4, 85, 'GH789IJ', 10.0, 40.0,'4HGCM82633A345678', 4),
                      (5, 50, 'IJ012KL', 4.5, 20.0, '5HGCM82633A456789', 5),
                      (6, 160, 'KL345MN', 6.0, 30.0, '6HGCM82633A567890', 6)
              ) AS new_data(id, kilometers_travelled, license_plate, remaining_fuel, total_fuel, vin, car_model_id)
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE vehicle.id = new_data.id);
SELECT setval('vehicle_seq', (SELECT MAX(id) FROM vehicle));

-- Notes
INSERT INTO note (id, content, author, date, vehicle_id)
SELECT * FROM (
                  VALUES
                      (1,'Routine check completed. No issues found.', 'Sophia Celeste', '2024-03-01 10:15:30'::timestamp, 1),
                      (2,'Customer reported unusual noise from the engine.', 'Luca Capello', '2024-03-02 14:30:45'::timestamp, 5),
                      (3,'Oil and filter changed during scheduled maintenance.', 'Sam Smith', '2024-03-03 09:20:15'::timestamp, 6)
              ) AS new_data (id, content, author, date, vehicle_id)
WHERE NOT EXISTS (SELECT 1 FROM note);
SELECT setval('note_seq', (SELECT MAX(id) FROM note));
-- Maintenance
INSERT INTO maintenance (id, description,  start_date, end_date, status, vehicle_id)
SELECT * FROM (
                  VALUES
                      (1, 'Brake Replacement', '2025-03-15'::DATE, '2025-03-20'::DATE, 'COMPLETED', 1),
                      (2, 'Oil Change', '2025-03-18'::DATE, '2025-03-19'::DATE, 'COMPLETED', 2),
                      (3, 'Battery Replacement', '2025-03-21'::DATE, '2025-03-22'::DATE, 'IN_PROGRESS', 3),
                      (4, 'Tire Alignment', '2025-03-23'::DATE, '2025-03-24'::DATE, 'COMPLETED', 4),
                      (5, 'Air Filter Replacement', '2025-03-25'::DATE, '2025-03-26'::DATE, 'IN_PROGRESS', 5),
                      (6, 'Suspension Check', '2025-03-28'::DATE, '2025-03-30'::DATE, 'SCHEDULED', 6)
              ) AS new_data(id, description, end_date, start_date, status, vehicle_id)
WHERE NOT EXISTS (SELECT 1 FROM maintenance WHERE maintenance.id = new_data.id);
SELECT setval('maintenance_seq', (SELECT MAX(id) FROM maintenance));


ALTER TABLE reservation ADD COLUMN paid BOOLEAN DEFAULT FALSE;

-- Reservation
INSERT INTO reservation (id, customer_id, vehicle_id, start_date, end_date, status, created_at, updated_at, paid)
SELECT * FROM (
                  VALUES
                      (1, 1, 1, '2025-04-01 10:00:00'::timestamp, '2025-04-03 10:00:00'::timestamp, 'CREATED', '2025-03-25 09:00:00'::timestamp, NULL, FALSE),
                      (2, 4, 2, '2025-04-05 14:00:00'::timestamp, '2025-04-10 14:00:00'::timestamp, 'DELIVERABLE', '2025-03-28 11:00:00'::timestamp, '2025-04-05 14:05:00'::timestamp, FALSE),
                      (3, 1, 6, '2025-04-07 08:00:00'::timestamp, '2025-04-12 08:00:00'::timestamp, 'CANCELLED', '2025-04-01 15:00:00'::timestamp, '2025-04-04 09:30:00'::timestamp, FALSE),
                      (4, 5, 4, '2025-04-15 09:30:00'::timestamp, '2025-04-20 09:30:00'::timestamp, 'CREATED', '2025-04-10 08:00:00'::timestamp, NULL, FALSE),
                      (5, 4, 5, '2025-04-18 13:00:00'::timestamp, '2025-04-23 13:00:00'::timestamp, 'RETURNED', '2025-04-12 10:00:00'::timestamp, '2025-04-23 15:00:00'::timestamp, FALSE)
              ) AS new_data(id, customer_id, vehicle_id, start_date, end_date, status, created_at, updated_at)
WHERE NOT EXISTS (SELECT 1 FROM reservation WHERE reservation.id = new_data.id);

SELECT setval('reservation_seq', (SELECT MAX(id) FROM reservation));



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
