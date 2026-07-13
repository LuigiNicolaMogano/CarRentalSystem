DO $$
DECLARE
  action_type regtype;
BEGIN
  SELECT a.atttypid::regtype
  INTO action_type
  FROM pg_attribute a
  JOIN pg_class c ON c.oid = a.attrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
  WHERE c.relname = 'access_logs'
    AND n.nspname = 'public'
    AND a.attname = 'action'
    AND a.attnum > 0
    AND NOT a.attisdropped;

  IF action_type = 'bytea'::regtype THEN
    ALTER TABLE public.access_logs
      ALTER COLUMN action TYPE VARCHAR(100)
      USING convert_from(action, 'UTF8');
  END IF;
END
$$;
