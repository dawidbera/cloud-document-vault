output "aws_region" {
  description = "Configured AWS region."
  value       = var.aws_region
}

output "localstack_endpoint" {
  description = "Configured LocalStack endpoint."
  value       = var.localstack_endpoint
}

output "documents_bucket_name" {
  description = "Private S3 bucket for stored documents."
  value       = aws_s3_bucket.documents.bucket
}

output "website_bucket_name" {
  description = "Public S3 bucket for static frontend hosting."
  value       = aws_s3_bucket.website.bucket
}

output "website_url" {
  description = "LocalStack path-style URL for the static frontend website."
  value       = "${var.localstack_endpoint}/${aws_s3_bucket.website.bucket}/index.html"
}

output "db_secret_name" {
  description = "Secrets Manager secret name storing PostgreSQL credentials."
  value       = aws_secretsmanager_secret.db_credentials.name
}

output "db_secret_arn" {
  description = "Secrets Manager secret ARN."
  value       = aws_secretsmanager_secret.db_credentials.arn
}

output "backend_iam_policy_arn" {
  description = "IAM policy ARN for the backend service."
  value       = aws_iam_policy.app_access.arn
}

output "rds_endpoint" {
  description = "RDS endpoint when enable_rds_resource is true; otherwise localhost Postgres."
  value       = var.enable_rds_resource ? aws_db_instance.postgres[0].endpoint : "${var.db_host}:${var.db_port}"
}
