# Multi-tenant ERP POC

One repository: Terraform infrastructure and a Spring Boot control plane for multi-tenant ERP onboarding.

```text
├── terrafrom_dv/     infrastructure — Postgres, S3, CONNECT grants, tenant outputs
└── erp-gateway/      control plane — registry, API, Flyway, RLS demo
```

| Layer | Folder | Responsibility |
|-------|--------|----------------|
| Infrastructure | `terrafrom_dv/` | Postgres databases, S3, `erp_app` CONNECT grants, `tenant_registry_hints` |
| Control plane | `erp-gateway/` | Tenant registry, `POST /api/v1/tenants`, Terraform apply orchestration, RLS |

**GitHub:** [YohannesTesfaye21/terrafrom_db_poc](https://github.com/YohannesTesfaye21/terrafrom_db_poc)

## Quick start

```bash
git clone git@github.com:YohannesTesfaye21/terrafrom_db_poc.git
cd terrafrom_db_poc

cp terrafrom_dv/terraform/dev/terraform.tfvars.example terrafrom_dv/terraform/dev/terraform.tfvars
cp terrafrom_dv/terraform/dev/tenants.auto.tfvars.json.example terrafrom_dv/terraform/dev/tenants.auto.tfvars.json

make up init apply    # infrastructure
make run              # control plane (port 18081)
```

Swagger: http://localhost:18081/swagger-ui.html

## Internal contract

| Artifact | Location | Used by |
|----------|----------|---------|
| Tenant registry DDL | `terrafrom_dv/schemas/erp_gateway_tenants.sql` | erp-gateway Flyway |
| Registry hint shape | `terrafrom_dv/schemas/tenant_registry_hints.example.json` | provisioning after `terraform output` |
| Tenant list for apply | `terrafrom_dv/terraform/dev/tenants.auto.tfvars.json` | written by API, read by Terraform |
| Module catalog | `erp-gateway/.../ModuleCatalog.java` | must match Terraform module keys |

## CI

| Workflow | Path | Checks |
|----------|------|--------|
| `terraform.yml` | `terrafrom_dv/` | `terraform fmt`, `init`, `validate` |
| `maven.yml` | `erp-gateway/` | `mvn test` |

## Docs

- [terrafrom_dv/README.md](terrafrom_dv/README.md) — infrastructure detail
- [erp-gateway/README.md](erp-gateway/README.md) — API and app detail
