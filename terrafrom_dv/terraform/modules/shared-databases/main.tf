resource "postgresql_database" "multitenant" {
  name  = var.database_name
  owner = var.owner_role

  lifecycle {
    prevent_destroy = true
  }
}
