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
  region                      = var.aws_region
  access_key                  = var.aws_access_key_id
  secret_key                  = var.aws_secret_access_key
  skip_credentials_validation = true
  skip_metadata_api_check     = true
  skip_requesting_account_id  = true
  s3_use_path_style           = true

  endpoints {
    s3 = var.aws_s3_endpoint
  }
}
