-- Replace the former full-table unique constraint with uniqueness among active
-- deliveries only. Run after the deliveries table and deleted column exist.
DO $$
DECLARE
    constraint_name text;
BEGIN
    FOR constraint_name IN
        SELECT c.conname
        FROM pg_constraint c
        JOIN pg_class t ON t.oid = c.conrelid
        JOIN pg_namespace n ON n.oid = t.relnamespace
        WHERE n.nspname = current_schema()
          AND t.relname = 'deliveries'
          AND c.contype = 'u'
          AND cardinality(c.conkey) = 1
          AND EXISTS (
              SELECT 1
              FROM pg_attribute a
              WHERE a.attrelid = c.conrelid
                AND a.attnum = c.conkey[1]
                AND a.attname = 'tracking_number'
          )
    LOOP
        EXECUTE format(
            'ALTER TABLE %I.%I DROP CONSTRAINT %I',
            current_schema(),
            'deliveries',
            constraint_name
        );
    END LOOP;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_deliveries_tracking_number_active
    ON deliveries (tracking_number)
    WHERE deleted = false;
