variable "database_name" {
  description = "Platform multi-tenant database (shared isolation_mode tenants)."
  type        = string
  default     = "multitenant_shared"
}

variable "owner_role" {
  description = "PostgreSQL role that owns the multi-tenant database."
  type        = string
  default     = null
}
