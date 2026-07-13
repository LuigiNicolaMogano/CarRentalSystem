CREATE OR REPLACE FUNCTION update_user_avg_reliability()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE users
    SET avg_reliability_score = (
        SELECT AVG(score)
        FROM user_reliability_scores
        WHERE user_id = NEW.user_id
        ),
        eligibility = CASE
            WHEN (
            SELECT AVG(score)
            FROM user_reliability_scores
            WHERE user_id = NEW.user_id
            ) < 3
                THEN false
            ELSE eligibility
            END
    WHERE id = NEW.user_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;