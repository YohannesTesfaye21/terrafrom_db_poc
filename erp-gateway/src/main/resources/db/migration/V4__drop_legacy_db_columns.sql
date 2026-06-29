ALTER TABLE tenants
    DROP COLUMN IF EXISTS gateway_db,
    DROP COLUMN IF EXISTS hr_db,
    DROP COLUMN IF EXISTS financial_db;
