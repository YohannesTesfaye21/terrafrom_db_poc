resource "postgresql_database" "gateway" {
  name  = var.database_name
  owner = var.owner_role

  lifecycle {
    prevent_destroy = true
  }
}
