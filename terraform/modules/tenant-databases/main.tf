locals {
  code_lower = lower(var.tenant_key)
}

resource "postgresql_database" "module" {
  for_each = toset(var.modules)
  name     = "${each.key}_tenant_${local.code_lower}"
  owner    = var.owner_role
}

# Intra-tenant shared DB (cross-module data for this tenant — NOT platform multitenancy).
resource "postgresql_database" "tenant_shared" {
  name  = "shared_tenant_${local.code_lower}"
  owner = var.owner_role
}
