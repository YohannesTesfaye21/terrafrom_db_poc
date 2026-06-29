resource "postgresql_role" "app" {
  count = var.create_app_role ? 1 : 0

  name     = var.role_name
  login    = true
  password = var.role_password
}

resource "postgresql_grant" "database_connect" {
  for_each = var.create_app_role ? toset(var.database_names) : toset([])

  role        = postgresql_role.app[0].name
  database    = each.value
  object_type = "database"
  privileges  = ["CONNECT"]
}
