ALTER TABLE public.business_products
    ADD COLUMN IF NOT EXISTS barcode varchar(64);

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1
            FROM pg_constraint
            WHERE conrelid = 'public.business_products'::regclass
              AND conname = 'uq_business_products_org_barcode'
        ) THEN
            ALTER TABLE public.business_products
                ADD CONSTRAINT uq_business_products_org_barcode
                    UNIQUE (organization_id, barcode);
        END IF;
    END;
$$;
