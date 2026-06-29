variable "create_app_role" {
  description = "Whether to create the application database role."
  type        = bool
  default     = true
}

variable "role_name" {
  description = "PostgreSQL login role used by application services."
  type        = string
  default     = "erp_app"
}

variable "role_password" {
  description = "Password for the application role."
  type        = string
  sensitive   = true
}

variable "database_names" {
  description = "Databases the app role may connect to."
  type        = list(string)
  default     = []
}
