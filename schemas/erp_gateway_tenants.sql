-- Reference contract for erp_gateway tenant registry (app-owned migration).
-- Terraform does not apply this file; use it in your application migration pipeline.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS tenants (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_key      VARCHAR(64) NOT NULL UNIQUE,
    code            VARCHAR(32) NOT NULL UNIQUE,
    domain          VARCHAR(255) NOT NULL UNIQUE,
    isolation_mode  VARCHAR(16) NOT NULL
        CHECK (isolation_mode IN ('dedicated', 'shared')),
    status          VARCHAR(16) NOT NULL DEFAULT 'provisioning'
        CHECK (status IN ('provisioning', 'active', 'suspended', 'deprovisioning')),

    gateway_db      VARCHAR(128) NOT NULL,
    hr_db           VARCHAR(128) NOT NULL,
    financial_db    VARCHAR(128) NOT NULL,

    schema_name     VARCHAR(64),

    db_host         VARCHAR(255) NOT NULL DEFAULT 'localhost',
    db_port         INT NOT NULL DEFAULT 5432,

    storage_bucket   VARCHAR(255),
    storage_prefix   VARCHAR(255),
    storage_region   VARCHAR(32),
    storage_endpoint VARCHAR(255),

    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_tenants_domain ON tenants(domain);
CREATE INDEX IF NOT EXISTS idx_tenants_code ON tenants(code);
CREATE INDEX IF NOT EXISTS idx_tenants_isolation_mode ON tenants(isolation_mode);
