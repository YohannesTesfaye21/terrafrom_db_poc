output "tenant_key" {
  value = var.tenant_key
}

output "code" {
  value = var.code
}

output "domain" {
  value = var.domain
}

output "modules" {
  value = var.modules
}

output "module_databases" {
  description = "Map of module name to dedicated database name."
  value       = { for module, db in postgresql_database.module : module => db.name }
}

output "tenant_shared_database" {
  description = "Intra-tenant shared database (cross-module, not platform multitenancy)."
  value       = postgresql_database.tenant_shared.name
}

output "databases" {
  description = "All databases for this dedicated tenant."
  value = merge(
    { for module, db in postgresql_database.module : module => db.name },
    { shared = postgresql_database.tenant_shared.name }
  )
}
