ALTER TABLE car_model
    ADD COLUMN image TEXT;

ALTER TABLE car_model
    ADD COLUMN description TEXT NOT NULL DEFAULT '';
