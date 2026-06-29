# erp-gateway

Control-plane half of the [Multi-tenant ERP POC](../README.md) monorepo.

Spring Boot tenant registry, API onboarding, Flyway migrations, and RLS demo. Infrastructure lives in [`../terrafrom_dv`](../terrafrom_dv).

## What this app owns

| Concern | Owner |
|---------|-------|
| Tenant registry (`erp_gateway` DB) | erp-gateway + Flyway |
| `POST /api/v1/tenants` → Terraform apply | erp-gateway |
| Business tables + RLS on `multitenant_shared` | erp-gateway Flyway (`db/migration/multitenant/`) |
| Postgres databases / S3 buckets | Terraform (`terrafrom_dv`) |

## Flow

```text
POST /api/v1/tenants
  → validate modules
  → save tenant (status=provisioning)
  → merge terraform/dev/tenants.auto.tfvars.json
  → terraform init && terraform apply
  → read tenant_registry_hints output
  → update tenant (module_databases, storage, status=active)
```

## Prerequisites

| Tool | Purpose |
|------|---------|
| Java 17 | Spring Boot runtime (`make run` sets `JAVA_HOME`) |
| Maven | Build and run |
| Terraform | Onboarded via `POST /api/v1/tenants` |
| Docker | Postgres + LocalStack (started from `../terrafrom_dv`) |

### One-time infrastructure setup

```bash
# from repo root
cp terrafrom_dv/terraform/dev/terraform.tfvars.example terrafrom_dv/terraform/dev/terraform.tfvars
cp terrafrom_dv/terraform/dev/tenants.auto.tfvars.json.example terrafrom_dv/terraform/dev/tenants.auto.tfvars.json
make up init apply
```

Or from `terrafrom_dv/`:

```bash
cp terraform/dev/terraform.tfvars.example terraform/dev/terraform.tfvars
cp terraform/dev/tenants.auto.tfvars.json.example terraform/dev/tenants.auto.tfvars.json
make up init apply
```

See [terrafrom_dv README](../terrafrom_dv/README.md) for troubleshooting (Terraform state drift, LocalStack bootstrap).

## Run

```bash
make run
```

Runs on port **18081**. Swagger: [http://localhost:18081/swagger-ui.html](http://localhost:18081/swagger-ui.html)

### Run with Terraform (full stack)

```bash
# from repo root
make up init apply   # infrastructure
make run             # control plane
```

### Verify

```bash
curl -s http://localhost:18081/api/v1/tenants | jq .
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:18081/swagger-ui.html   # 302
```

### Stop

```bash
make stop    # kills process listening on :18081
```

## Data sources

The app uses **two** Postgres databases:

| Database | Owner | Migrations |
|----------|-------|------------|
| `erp_gateway` | Spring primary `DataSource` + JPA (`tenants` table) | `db/migration/V*.sql` |
| `multitenant_shared` | Named bean `multitenantDataSource` (RLS demo) | `db/migration/multitenant/` |

`MultitenantDataSourceConfig` declares an explicit `@Primary` `DataSource` and `Flyway` bean for `erp_gateway`. Without `@Primary`, Spring Boot auto-configuration backs off when any custom `DataSource` bean exists, and JPA would incorrectly bind to `multitenant_shared` (missing `tenants` table → `Schema-validation: missing table [tenants]`).

Connection settings: `src/main/resources/application.yml` (`spring.datasource.*` and `app.multitenant.datasource.*`).

## API

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/tenants` | Onboard tenant + Terraform |
| GET | `/api/v1/tenants` | List tenants (`?isolationMode=shared`) |
| GET | `/api/v1/tenants/{key}` | Get tenant |
| GET | `/api/v1/demo/{key}/{module}/db-health` | Probe module DB |
| POST | `/api/v1/demo/orders` | Create RLS-protected order (header `X-Tenant-Domain`) |
| GET | `/api/v1/demo/orders` | List orders visible to tenant (RLS) |

### Create dedicated tenant

```bash
curl -s -X POST http://localhost:18081/api/v1/tenants \
  -H 'Content-Type: application/json' \
  -d '{
    "tenantKey": "retail003",
    "code": "RETAIL003",
    "domain": "retail.erp.local",
    "isolationMode": "dedicated",
    "modules": ["erp", "hr"]
  }'
```

### Shared-mode RLS demo

```bash
# Create order as banks002 tenant
curl -s -X POST http://localhost:18081/api/v1/demo/orders?amount=99.50 \
  -H 'X-Tenant-Domain: banks.erp.local'

# List orders visible to that tenant only
curl -s http://localhost:18081/api/v1/demo/orders \
  -H 'X-Tenant-Domain: banks.erp.local'
```

## Troubleshooting

### `Schema-validation: missing table [tenants]` on startup

JPA is connected to the wrong database (usually `multitenant_shared` instead of `erp_gateway`). Confirm `MultitenantDataSourceConfig` has `@Primary` on the gateway `DataSource` and `Flyway` beans. Check Flyway ran on the gateway DB:

```bash
PGPASSWORD=changeme psql -h localhost -p 15432 -U postgres -d erp_gateway -c '\dt'
```

You should see `tenants` and `flyway_schema_history`.

### Port 18081 already in use

```bash
make stop
make run
```

### Terraform apply fails during tenant onboarding

Ensure `../terrafrom_dv` is up (`make up` from repo root), initialized (`make init`), and that you run the app from `erp-gateway/` or use `make run` from the repo root.

## Config

Defaults resolve `../terrafrom_dv` within this monorepo. `make run` in `erp-gateway/` exports absolute `TERRAFORM_*` paths automatically.

```bash
export TERRAFORM_ROOT=/path/to/terrafrom_dv
export TERRAFORM_ENV_DIR=/path/to/terrafrom_dv/terraform/dev
export TERRAFORM_TENANTS_JSON=/path/to/terrafrom_dv/terraform/dev/tenants.auto.tfvars.json
```

## Tests

```bash
mvn test
```

Includes `MultitenantRlsIntegrationTest` (Testcontainers) proving Tenant A cannot read Tenant B orders.

## POC note

Spring Boot runs `terraform apply` via `ProcessBuilder`. For production, replace with CI (PR + review) or Terraform Cloud — same contract, safer ops.
