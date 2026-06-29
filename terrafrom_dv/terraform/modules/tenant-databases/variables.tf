variable "tenant_key" {
  description = "Stable lowercase tenant key (e.g. cbe0001)."
  type        = string

  validation {
    condition     = can(regex("^[a-z0-9]+$", var.tenant_key))
    error_message = "tenant_key must be lowercase alphanumeric."
  }
}

variable "code" {
  description = "Human-readable tenant code (e.g. CBE001)."
  type        = string
}

variable "domain" {
  description = "Tenant domain for app registry."
  type        = string
}

variable "modules" {
  description = "Enabled modules for this dedicated tenant (one DB per module)."
  type        = list(string)

  validation {
    condition     = length(var.modules) > 0
    error_message = "Dedicated tenants require at least one module."
  }

  validation {
    condition = alltrue([
      for module in var.modules : can(regex("^[a-z][a-z0-9_]*$", module))
    ])
    error_message = "Module names must be lowercase (e.g. erp, hr, finance)."
  }
}

variable "owner_role" {
  description = "PostgreSQL role that owns tenant databases."
  type        = string
  default     = null
}
