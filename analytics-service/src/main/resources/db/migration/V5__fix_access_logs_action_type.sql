DO $$
BEGIN
  IF EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_name = 'access_logs'
      AND column_name = 'action'
      AND data_type = 'bytea'
  ) THEN
    ALTER TABLE access_logs
      ALTER COLUMN action TYPE VARCHAR(100)
      USING convert_from(action, 'UTF8');
  END IF;
END
$$;
