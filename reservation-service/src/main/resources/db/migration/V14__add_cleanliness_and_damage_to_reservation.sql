ALTER TABLE reservation
    ADD COLUMN cleanliness VARCHAR(20) NOT NULL DEFAULT 'EXCELLENT',
    ADD COLUMN damage_description TEXT;

ALTER TABLE reservation
    ADD CONSTRAINT chk_cleanliness CHECK (cleanliness IN ('EXCELLENT', 'GOOD', 'FAIR', 'POOR'));