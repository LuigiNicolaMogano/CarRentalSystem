-- Creazione tabella tracking_status prima
CREATE TABLE tracking_status (
                                 car_id BIGINT PRIMARY KEY,
                                 tracking BOOLEAN NOT NULL DEFAULT TRUE
);

-- Creazione tabella gps_data con FK su tracking_status
CREATE TABLE gps_data (
                          id SERIAL PRIMARY KEY,
                          car_id BIGINT NOT NULL,
                          timestamp TIMESTAMP NOT NULL,
                          latitude DOUBLE PRECISION NOT NULL,
                          longitude DOUBLE PRECISION NOT NULL,
                          CONSTRAINT fk_tracking_status
                              FOREIGN KEY (car_id)
                                  REFERENCES tracking_status(car_id)
                                  ON DELETE CASCADE
);

-- Inserimento dati di test per tracking_status
INSERT INTO tracking_status (car_id, tracking) VALUES (1, TRUE);

-- Inserimento dati di test per gps_data
INSERT INTO gps_data (car_id, timestamp, latitude, longitude)
VALUES (1, NOW(), 45.12345, 7.12345);
