locals {
  dedicated_tenants = {
    for key, tenant in var.tenants : key => tenant
    if tenant.isolation_mode == "dedicated"
  }

  shared_tenants = {
    for key, tenant in var.tenants : key => tenant
    if tenant.isolation_mode == "shared"
  }

  provision_platform_multitenant_db = length(local.shared_tenants) > 0 || var.enable_platform_multitenant_db

  platform_multitenant_db = length(module.platform_multitenant_database) > 0 ? module.platform_multitenant_database[0].database_name : var.multitenant_database_name

  shared_storage_bucket = length(module.shared_storage) > 0 ? module.shared_storage[0].bucket_name : var.shared_storage_bucket_name

  dedicated_registry_hints = {
    for key, tenant in module.tenant_databases : key => {
      tenant_key       = key
      code             = tenant.code
      domain           = tenant.domain
      isolation_mode   = "dedicated"
      status           = "provisioning"
      modules          = tenant.modules
      module_databases = tenant.module_databases
      tenant_shared_db = tenant.tenant_shared_database
      multitenant_db   = null
      schema_name      = null
      db_host          = var.postgres_host
      db_port          = var.postgres_port
      storage_bucket   = module.tenant_storage[key].bucket_name
      storage_prefix   = null
      storage_region   = var.aws_region
      storage_endpoint = var.aws_s3_endpoint
    }
  }

  shared_registry_hints = {
    for key, tenant in local.shared_tenants : key => {
      tenant_key       = key
      code             = tenant.code
      domain           = tenant.domain
      isolation_mode   = "shared"
      status           = "provisioning"
      modules          = tenant.modules
      module_databases = { for module in tenant.modules : module => local.platform_multitenant_db }
      tenant_shared_db = null
      multitenant_db   = local.platform_multitenant_db
      schema_name      = "tenant_${key}"
      db_host          = var.postgres_host
      db_port          = var.postgres_port
      storage_bucket   = local.shared_storage_bucket
      storage_prefix   = "tenant_${key}/"
      storage_region   = var.aws_region
      storage_endpoint = var.aws_s3_endpoint
    }
  }

  tenant_registry_hints = merge(local.dedicated_registry_hints, local.shared_registry_hints)

  dedicated_database_names = flatten([
    for tenant in module.tenant_databases : values(tenant.databases)
  ])

  all_app_database_names = distinct(concat(
    [var.master_database_name],
    local.provision_platform_multitenant_db ? [local.platform_multitenant_db] : [],
    local.dedicated_database_names
  ))
}
