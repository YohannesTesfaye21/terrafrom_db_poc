output "bucket_name" {
  value = aws_s3_bucket.shared.bucket
}

output "bucket_arn" {
  value = aws_s3_bucket.shared.arn
}
