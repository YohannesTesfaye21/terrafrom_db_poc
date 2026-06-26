provider "postgresql" {
  host            = var.postgres_host
  port            = var.postgres_port
  database        = var.postgres_admin_database
  username        = var.postgres_admin_user
  password        = var.postgres_admin_password
  sslmode         = var.postgres_sslmode
  connect_timeout = var.postgres_connect_timeout
  superuser       = false
}

provider "aws" {
  region = var.aws_region
}
