output "master_database" {
  description = "Master gateway database name (control plane)."
  value       = module.master_database.database_name
}

output "multitenant_database" {
  description = "Platform multi-tenant database (shared isolation_mode)."
  value       = length(module.platform_multitenant_database) > 0 ? module.platform_multitenant_database[0].database_name : null
}

output "tenant_databases" {
  description = "Dedicated tenant databases keyed by tenant_key (modules + intra-tenant shared)."
  value = {
    for key, tenant in module.tenant_databases : key => tenant.databases
  }
}

output "tenant_storage_buckets" {
  description = "Dedicated per-tenant S3 bucket names keyed by tenant_key."
  value = {
    for key, storage in module.tenant_storage : key => storage.bucket_name
  }
}

output "shared_storage_bucket" {
  description = "Shared-tenant S3 bucket name (null when not provisioned)."
  value       = length(module.shared_storage) > 0 ? module.shared_storage[0].bucket_name : null
}

output "tenant_registry_hints" {
  description = "Metadata to sync into erp_gateway.tenants after apply."
  value       = local.tenant_registry_hints
}

output "dedicated_tenant_keys" {
  value = keys(local.dedicated_tenants)
}

output "shared_tenant_keys" {
  value = keys(local.shared_tenants)
}

output "app_database_role" {
  description = "Application PostgreSQL role with CONNECT grants (null when disabled)."
  value       = module.app_database_roles.role_name
}
