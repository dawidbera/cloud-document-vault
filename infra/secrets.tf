resource "aws_secretsmanager_secret" "db_credentials" {
  name                    = var.db_secret_name
  description             = "Database credentials for Cloud-Native Document Vault PostgreSQL instance."
  recovery_window_in_days = 0
}

resource "aws_secretsmanager_secret_version" "db_credentials" {
  secret_id = aws_secretsmanager_secret.db_credentials.id
  secret_string = jsonencode({
    username = var.db_username
    password = var.db_password
    dbname   = var.db_name
    host     = var.db_host
    port     = var.db_port
  })
}
