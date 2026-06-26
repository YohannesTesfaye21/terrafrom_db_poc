output "database_name" {
  description = "Master gateway database name."
  value       = postgresql_database.gateway.name
}
