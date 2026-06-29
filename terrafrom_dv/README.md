# terrafrom_dv

Infrastructure half of the [Multi-tenant ERP POC](../README.md) monorepo.

Terraform for multi-tenant ERP databases, modules, and storage. The Spring Boot control plane lives in [`../erp-gateway`](../erp-gateway).

## Ownership split

| Layer | Owner | Responsibility |
|-------|-------|----------------|
| **This repo** | Terraform | Postgres databases, S3 buckets, `erp_app` CONNECT grants |
| **erp-gateway** | Application | Tenant registry, API, Flyway on `erp_gateway` + `multitenant_shared`, RLS enforcement |

Canonical registry contract: `schemas/erp_gateway_tenants.sql` and `schemas/tenant_registry_hints.example.json`.

## POC status

| Capability | Status |
|------------|--------|
| Dedicated + shared Terraform paths | Done |
| Local dev (Postgres + LocalStack) | Done |
| `tenant_registry_hints` output | Done |
| API onboarding via erp-gateway | Done (`erp-gateway/` in this repo) |
| Shared-mode RLS demo | Done in erp-gateway |
| Production (RDS, secrets, CI apply) | Not in scope |

## Isolation modes

### Dedicated (`isolation_mode = "dedicated"`)

Per tenant, based on **enabled modules**:

| DB type | Count | Example (CBE, 4 modules) |
|---------|-------|--------------------------|
| Module DBs | N (one per module) | `erp_tenant_cbe0001`, `hr_tenant_cbe0001`, … |
| Intra-tenant shared | 1 (cross-module) | `shared_tenant_cbe0001` |
| S3 bucket | 1 | `erp-tenant-cbe0001` |

### Shared (`isolation_mode = "shared"`)

| Resource | Count | Name |
|----------|-------|------|
| Multi-tenant DB | 1 | `multitenant_shared` |
| S3 | 1 bucket + prefix per tenant | `erp-shared` / `tenant_{key}/` |

RLS and business schemas are **app-owned** (Flyway in erp-gateway), not Terraform.

## Prerequisites

| Tool | Purpose |
|------|---------|
| Docker + Docker Compose | Postgres and LocalStack |
| Terraform | `terraform/dev` apply |
| AWS CLI | LocalStack bootstrap (`make bootstrap`) |
| Java 17 + Maven | `erp-gateway/` in this repo |

Optional: [LocalStack auth token](https://app.localstack.cloud) for persistence — copy `.env.example` to `.env` and set `LOCALSTACK_AUTH_TOKEN`.

### One-time config (gitignored)

```bash
cp terraform/dev/terraform.tfvars.example terraform/dev/terraform.tfvars
cp terraform/dev/tenants.auto.tfvars.json.example terraform/dev/tenants.auto.tfvars.json
```

`terraform.tfvars` must match `docker-compose.yml` (Postgres on `localhost:15432`, password `changeme`).

## Quick start (Terraform only)

```bash
make up          # Postgres :15432 + LocalStack :4566
make init
make apply
make output      # tenant_registry_hints JSON
```

## Run the full stack (Terraform + Spring Boot)

Start infrastructure, then the API (from repo root or each folder):

```bash
# 1. This repo — infrastructure
cd terrafrom_dv
make up
make init
make apply

# 2. Sibling repo — Spring Boot control plane
cd ../erp-gateway
make run
```

### Local endpoints

| Service | URL / address |
|---------|----------------|
| Postgres | `localhost:15432` (user `postgres`, password `changeme`) |
| LocalStack (S3, DynamoDB) | `http://localhost:4566` |
| erp-gateway API | `http://localhost:18081` |
| Swagger UI | `http://localhost:18081/swagger-ui.html` |

### Verify

```bash
# Terraform registry hints
make output

# API health (erp-gateway must be running)
curl -s http://localhost:18081/api/v1/tenants | jq .
```

### Stop

```bash
# Spring Boot (from ../erp-gateway)
make stop

# Docker stack (from this repo)
make down
```

## Troubleshooting

### `database "…" already exists` on `terraform apply`

Postgres already has databases that are missing from Terraform state (common after a volume reset or manual DB creation). Import them, then apply again.

The `app_database_roles` module uses a `for_each` over database names that are unknown until databases are in state. Import with grants disabled first:

```bash
cd terraform/dev
export AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test AWS_DEFAULT_REGION=us-east-1 AWS_ENDPOINT_URL=http://localhost:4566

# Import each existing database (adjust keys/names to match your tenants)
terraform import -var=create_app_database_role=false \
  'module.master_database.postgresql_database.gateway' erp_gateway
terraform import -var=create_app_database_role=false \
  'module.platform_multitenant_database[0].postgresql_database.multitenant' multitenant_shared
terraform import -var=create_app_database_role=false \
  'module.tenant_databases["cbe0001"].postgresql_database.module["erp"]' erp_tenant_cbe0001
# … repeat for other tenant/module databases in Postgres

terraform apply -auto-approve -var=create_app_database_role=false
terraform apply -auto-approve   # re-enable erp_app CONNECT grants (default)
```

List databases in Postgres:

```bash
PGPASSWORD=changeme psql -h localhost -p 15432 -U postgres -c '\l'
```

List what Terraform already tracks:

```bash
cd terraform/dev && terraform state list
```

### LocalStack / Terraform state bucket missing

```bash
make bootstrap    # creates S3 state bucket + DynamoDB lock table on LocalStack
make init
```

### Reset LocalStack data only

```bash
make reset-localstack
```

## Demo script

With erp-gateway running (`make run` from repo root or `erp-gateway/`):

```bash
./scripts/demo-onboard.sh
```

## Tenant config (`tenants.auto.tfvars.json`)

Gitignored — copied from `terraform/dev/tenants.auto.tfvars.json.example`. Updated by erp-gateway on `POST /api/v1/tenants`.

## API (erp-gateway)

Swagger: `http://localhost:18081/swagger-ui.html`

```json
POST /api/v1/tenants
{
  "tenantKey": "cbe0001",
  "code": "CBE001",
  "domain": "cbe.erp.local",
  "isolationMode": "dedicated",
  "modules": ["erp", "hr", "finance", "inventory"]
}
```

## Database roles

When `create_app_database_role = true` (default), Terraform creates `erp_app` with `CONNECT` on all provisioned databases. Table-level grants and RLS remain application-owned.

## Repo layout

```text
terrafrom_dv/
├── docker-compose.yml
├── Makefile
├── schemas/              # reference contracts (not applied by Terraform)
├── scripts/demo-onboard.sh
└── terraform/
    ├── dev/              # local POC environment
    └── modules/          # master, tenant, shared, storage, app-database-roles
```
