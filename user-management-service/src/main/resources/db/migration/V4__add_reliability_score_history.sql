-- 1. Rename the existing column
ALTER TABLE users
    RENAME COLUMN reliability_score TO avg_reliability_score;

CREATE SEQUENCE IF NOT EXISTS user_reliability_scores_seq START WITH 1 INCREMENT BY 50;

-- 2. Create the historical scores table
CREATE TABLE user_reliability_scores
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('user_reliability_scores_seq'),
    user_id    BIGINT NOT NULL,
    score      DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- 3. Function to update the average
CREATE OR REPLACE FUNCTION update_user_avg_reliability()
RETURNS TRIGGER AS $$
BEGIN
UPDATE users
SET avg_reliability_score = (
    SELECT AVG(score)
    FROM user_reliability_scores
    WHERE user_id = NEW.user_id
)
WHERE id = NEW.user_id;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 4. Trigger on insert in the scores table
CREATE TRIGGER trg_update_user_avg_reliability
    AFTER INSERT ON user_reliability_scores
    FOR EACH ROW
    EXECUTE FUNCTION update_user_avg_reliability();
