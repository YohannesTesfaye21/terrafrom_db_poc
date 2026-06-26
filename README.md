# terrafrom_dv

Terraform infrastructure for multi-tenant ERP databases, modules, and storage.

## Isolation modes

### Dedicated (`isolation_mode = "dedicated"`)

Per tenant, based on **enabled modules**:

| DB type | Count | Example (CBE, 4 modules) |
|---------|-------|--------------------------|
| Module DBs | N (one per module) | `erp_tenant_cbe0001`, `hr_tenant_cbe0001`, `finance_tenant_cbe0001`, `inventory_tenant_cbe0001` |
| Intra-tenant shared | 1 (cross-module, **not** platform multitenancy) | `shared_tenant_cbe0001` |
| S3 bucket | 1 | `erp-tenant-cbe0001` |

**CBE (4 modules) → 5 databases**  
**BOS (2 modules) → 3 databases** (`erp`, `hr` + `shared_tenant_bos`)

### Shared (`isolation_mode = "shared"`)

Platform **multi-tenant** model:

| Resource | Count | Name |
|----------|-------|------|
| Multi-tenant DB | 1 (all shared tenants) | `multitenant_shared` |
| S3 | 1 bucket + prefix per tenant | `erp-shared` / `tenant_{key}/` |

All registered modules for a shared tenant route to **`multitenant_shared`** (RLS / `tenant_id` in app).

## Control plane

`erp_gateway` — tenant registry (Spring Boot + Flyway).

## Tenant config (`tenants.auto.tfvars.json`)

```json
{
  "tenants": {
    "cbe0001": {
      "code": "CBE001",
      "domain": "cbe.erp.local",
      "isolation_mode": "dedicated",
      "modules": ["erp", "hr", "finance", "inventory"]
    },
    "bos0002": {
      "code": "BOS002",
      "domain": "bos.erp.local",
      "isolation_mode": "dedicated",
      "modules": ["erp", "hr"]
    },
    "banks002": {
      "code": "BANKS002",
      "domain": "banks.erp.local",
      "isolation_mode": "shared",
      "modules": ["erp", "hr", "finance"]
    }
  }
}
```

## API (Spring Boot)

Swagger: `POST /api/v1/tenants` with `modules` array → Terraform apply.

```json
{
  "tenantKey": "cbe0001",
  "code": "CBE001",
  "domain": "cbe.erp.local",
  "isolationMode": "dedicated",
  "modules": ["erp", "hr", "finance", "inventory"]
}
```
