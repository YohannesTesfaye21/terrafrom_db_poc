output "role_name" {
  description = "Application PostgreSQL role name."
  value       = var.create_app_role ? postgresql_role.app[0].name : null
}
