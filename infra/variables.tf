variable "aws_region" {
  description = "Target AWS region for LocalStack or AWS deployment."
  type        = string
  default     = "us-east-1"
}

variable "localstack_endpoint" {
  description = "LocalStack edge endpoint URL."
  type        = string
  default     = "http://localhost:4566"
}

variable "project_name" {
  description = "Prefix applied to provisioned cloud resources."
  type        = string
  default     = "doc-vault"
}

variable "documents_bucket_name" {
  description = "Private S3 bucket name for storing uploaded documents."
  type        = string
  default     = "doc-vault-documents"
}

variable "website_bucket_name" {
  description = "Public S3 bucket name for hosting the compiled Angular frontend."
  type        = string
  default     = "doc-vault-frontend"
}

variable "db_secret_name" {
  description = "Secrets Manager secret name storing PostgreSQL credentials."
  type        = string
  default     = "doc-vault/db-credentials"
}

variable "db_name" {
  description = "PostgreSQL database name."
  type        = string
  default     = "docvault"
}

variable "db_username" {
  description = "PostgreSQL username stored in Secrets Manager."
  type        = string
  default     = "docvault_admin"
}

variable "db_password" {
  description = "PostgreSQL password stored in Secrets Manager for local development."
  type        = string
  sensitive   = true
  default     = "docvault-local-dev-pw"
}

variable "db_host" {
  description = "PostgreSQL hostname."
  type        = string
  default     = "localhost"
}

variable "db_port" {
  description = "PostgreSQL port."
  type        = number
  default     = 5432
}

variable "enable_rds_resource" {
  description = "Provision aws_db_instance. Keep false for LocalStack Community (RDS is Pro-only); set true for LocalStack Pro or AWS."
  type        = bool
  default     = false
}
