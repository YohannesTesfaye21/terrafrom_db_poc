variable "bucket_name" {
  description = "S3 bucket for shared-tenant object storage (prefix per tenant in registry hints)."
  type        = string
  default     = "erp-shared"
}
