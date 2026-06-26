output "master_database" {
  value = module.master_database.database_name
}

output "multitenant_database" {
  value = length(module.platform_multitenant_database) > 0 ? module.platform_multitenant_database[0].database_name : null
}

output "tenant_databases" {
  value = {
    for key, tenant in module.tenant_databases : key => tenant.databases
  }
}

output "tenant_registry_hints" {
  value = local.tenant_registry_hints
}
