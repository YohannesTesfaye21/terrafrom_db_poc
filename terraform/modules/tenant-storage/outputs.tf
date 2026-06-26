output "tenant_key" {
  value = var.tenant_key
}

output "bucket_name" {
  value = aws_s3_bucket.tenant.bucket
}

output "bucket_arn" {
  value = aws_s3_bucket.tenant.arn
}
