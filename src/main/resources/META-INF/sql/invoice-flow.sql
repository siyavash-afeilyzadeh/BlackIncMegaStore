BEGIN;

ALTER TABLE orders ADD COLUMN IF NOT EXISTS inventory_id BIGINT REFERENCES inventories(id);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS stock_applied BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS paid_amount NUMERIC(15,2) NOT NULL DEFAULT 0;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pending_amount NUMERIC(15,2) NOT NULL DEFAULT 0;
ALTER TABLE cashiers ADD COLUMN IF NOT EXISTS balance NUMERIC(19,2) NOT NULL DEFAULT 0;
ALTER TABLE payments ADD COLUMN IF NOT EXISTS direction VARCHAR(20);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS bank_account_id BIGINT REFERENCES bank_accounts(id);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS posted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE transactions ALTER COLUMN bank_account_id DROP NOT NULL;
ALTER TABLE transactions ADD COLUMN IF NOT EXISTS payment_id BIGINT REFERENCES payments(id);
ALTER TABLE deliveries ADD COLUMN IF NOT EXISTS order_id BIGINT UNIQUE REFERENCES orders(id);
ALTER TABLE deliveries ALTER COLUMN courier_id DROP NOT NULL;

UPDATE orders invoice SET paid_amount = COALESCE(
    (SELECT SUM(payment.amount) FROM payments payment WHERE payment.order_id = invoice.id
     AND payment.deleted = FALSE AND payment.status = 'COMPLETED'), 0),
    pending_amount = COALESCE(
    (SELECT SUM(payment.amount) FROM payments payment WHERE payment.order_id = invoice.id
     AND payment.deleted = FALSE AND payment.status = 'PENDING'), 0);

DO $$
DECLARE rule RECORD;
BEGIN
    FOR rule IN SELECT conname FROM pg_constraint
        WHERE conrelid = 'orders'::regclass AND contype = 'c'
        AND pg_get_constraintdef(oid) ILIKE '%shippingstatus%'
    LOOP
        EXECUTE format('ALTER TABLE orders DROP CONSTRAINT %I', rule.conname);
    END LOOP;
    FOR rule IN SELECT conname FROM pg_constraint
        WHERE conrelid = 'deliveries'::regclass AND contype = 'c'
        AND pg_get_constraintdef(oid) ILIKE '%status%'
    LOOP
        EXECUTE format('ALTER TABLE deliveries DROP CONSTRAINT %I', rule.conname);
    END LOOP;
END $$;

ALTER TABLE orders ADD CONSTRAINT orders_shippingstatus_check
    CHECK (shippingstatus IN ('PENDING', 'SHIPPED', 'DELIVERED', 'CANCELLED'));
ALTER TABLE deliveries ADD CONSTRAINT deliveries_status_check
    CHECK (status IN ('PREPARING', 'SENT', 'DELIVERED', 'FAILED', 'CANCELLED'));

COMMIT;
