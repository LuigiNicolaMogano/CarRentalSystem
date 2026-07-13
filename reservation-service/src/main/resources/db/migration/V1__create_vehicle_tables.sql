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


ALTER TABLE car_model
    ADD CONSTRAINT check_car_model_engineType
        CHECK (car_model.engine_type IN ('Petrol', 'Diesel', 'Electric', 'Hybrid'));

ALTER TABLE car_model
    ADD CONSTRAINT check_car_model_transmissionType
        CHECK (car_model.transmission_type IN ('Manual', 'Automatic'));

ALTER TABLE car_model
    ADD CONSTRAINT check_car_model_drivetrain
        CHECK (car_model.drivetrain IN ('FWD', 'RWD', 'AWD'));

ALTER TABLE maintenance
    ADD CONSTRAINT check_maintenance_status
        CHECK (maintenance.status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED'));

ALTER TABLE vehicle
    ADD CONSTRAINT check_vehicle_availability
        CHECK (vehicle.availability IN ('AVAILABLE', 'RENTED', 'MAINTENANCE'));
