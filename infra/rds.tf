# RDS PostgreSQL definition for LocalStack Pro or AWS.
# LocalStack Community does not emulate RDS; set enable_rds_resource=true only for Pro/AWS.
resource "aws_db_instance" "postgres" {
  count = var.enable_rds_resource ? 1 : 0

  identifier          = "${var.project_name}-postgres"
  engine              = "postgres"
  engine_version      = "16.3"
  instance_class      = "db.t3.micro"
  allocated_storage   = 20
  storage_type        = "gp3"
  db_name             = var.db_name
  username            = var.db_username
  password            = var.db_password
  publicly_accessible = false
  skip_final_snapshot = true
}
