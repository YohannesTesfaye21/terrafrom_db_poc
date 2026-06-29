variable "postgres_host" {
  description = "PostgreSQL host (localhost, RDS endpoint, etc.)."
  type        = string
}

variable "postgres_port" {
  description = "PostgreSQL port."
  type        = number
  default     = 5432
}

variable "postgres_admin_database" {
  description = "Database used for admin connections (usually postgres)."
  type        = string
  default     = "postgres"
}

variable "postgres_admin_user" {
  description = "PostgreSQL admin user with CREATE DATABASE permission."
  type        = string
}

variable "postgres_admin_password" {
  description = "Password for the PostgreSQL admin user."
  type        = string
  sensitive   = true
}

variable "postgres_sslmode" {
  description = "PostgreSQL SSL mode (disable, require, verify-full, etc.)."
  type        = string
  default     = "disable"
}

variable "postgres_connect_timeout" {
  description = "Connection timeout in seconds."
  type        = number
  default     = 15
}

variable "master_database_name" {
  description = "Name of the master gateway database."
  type        = string
  default     = "erp_gateway"
}

variable "database_owner_role" {
  description = "Optional PostgreSQL role to own created databases."
  type        = string
  default     = null
}

variable "enable_platform_multitenant_db" {
  description = "Provision the platform multi-tenant database even when no shared tenants exist yet."
  type        = bool
  default     = false
}

variable "multitenant_database_name" {
  description = "Single platform DB used when isolation_mode is shared (RLS / tenant_id)."
  type        = string
  default     = "multitenant_shared"
}

variable "tenants" {
  description = "Tenant registry. Dedicated: N module DBs + 1 intra-tenant shared DB. Shared: platform multitenant DB."
  type = map(object({
    code           = string
    domain         = string
    isolation_mode = optional(string, "dedicated")
    modules        = optional(list(string), [])
  }))
  default = {}

  validation {
    condition = alltrue([
      for tenant in values(var.tenants) :
      contains(["dedicated", "shared"], tenant.isolation_mode)
    ])
    error_message = "Each tenant isolation_mode must be 'dedicated' or 'shared'."
  }

  validation {
    condition = alltrue([
      for tenant in values(var.tenants) :
      tenant.isolation_mode != "dedicated" || length(tenant.modules) > 0
    ])
    error_message = "Dedicated tenants must declare at least one module."
  }
}

variable "aws_region" {
  description = "AWS region for tenant S3 buckets."
  type        = string
  default     = "us-east-1"
}

variable "aws_access_key_id" {
  description = "AWS access key (LocalStack test creds in dev)."
  type        = string
  default     = "test"
  sensitive   = true
}

variable "aws_secret_access_key" {
  description = "AWS secret key (LocalStack test creds in dev)."
  type        = string
  default     = "test"
  sensitive   = true
}

variable "aws_s3_endpoint" {
  description = "Optional S3 endpoint override (LocalStack in dev)."
  type        = string
  default     = "http://localhost:4566"
}

variable "shared_storage_bucket_name" {
  description = "S3 bucket for shared-tenant file storage."
  type        = string
  default     = "erp-shared"
}

variable "create_app_database_role" {
  description = "Create erp_app PostgreSQL role with CONNECT on provisioned databases."
  type        = bool
  default     = true
}

variable "app_database_role_name" {
  description = "Application PostgreSQL login role."
  type        = string
  default     = "erp_app"
}

variable "app_database_role_password" {
  description = "Password for the application PostgreSQL role."
  type        = string
  default     = "erp_app_dev"
  sensitive   = true
}
