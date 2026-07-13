DO $$
DECLARE
  user_id_type regtype;
BEGIN
  SELECT a.atttypid::regtype
  INTO user_id_type
  FROM pg_attribute a
  JOIN pg_class c ON c.oid = a.attrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
  WHERE c.relname = 'access_logs'
    AND n.nspname = 'public'
    AND a.attname = 'user_id'
    AND a.attnum > 0
    AND NOT a.attisdropped;

  IF user_id_type = 'bigint'::regtype THEN
    ALTER TABLE public.access_logs
      ALTER COLUMN user_id TYPE VARCHAR(255)
      USING user_id::varchar;
  END IF;
END
$$;

DROP INDEX IF EXISTS idx_access_logs_user_id;
CREATE INDEX IF NOT EXISTS idx_access_logs_user_id ON access_logs(user_id);
