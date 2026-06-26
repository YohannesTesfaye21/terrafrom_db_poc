output "database_name" {
  description = "Platform multi-tenant database name."
  value       = postgresql_database.multitenant.name
}

output "multitenant_database" {
  description = "Alias for database_name."
  value       = postgresql_database.multitenant.name
}
