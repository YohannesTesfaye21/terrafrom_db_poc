variable "database_name" {
  description = "Name of the master gateway database."
  type        = string
  default     = "erp_gateway"
}

variable "owner_role" {
  description = "PostgreSQL role that owns the master database."
  type        = string
  default     = null
}
