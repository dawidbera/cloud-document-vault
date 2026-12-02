# Cloud-Native Document Vault

A full-stack AWS-native document vault running locally against **LocalStack** and **PostgreSQL**, built with **Terraform**, **Spring Boot (Java 21 + AWS SDK v2)**, and **Angular 19**.

> [!NOTE]
> Database credentials are never hardcoded in `application.properties`. At startup, the Spring Boot backend resolves PostgreSQL connection details dynamically from AWS Secrets Manager (`doc-vault/db-credentials`).

## Demo

![Cloud-Native Document Vault Demo](docs/assets/demo.gif)

## Architecture

```mermaid
flowchart LR
    Browser["User Browser"] -->|"Static Assets (HTTP)"| WebsiteS3["S3 Website Bucket (doc-vault-frontend)"]
    Browser -->|"REST API (JSON / Multipart)"| Backend["Spring Boot API (Java 21)"]
    Browser -->|"Presigned GET URL"| StorageS3["Private S3 Bucket (doc-vault-documents)"]
    Backend -->|"GetSecretValue"| SecretsMgr["AWS Secrets Manager"]
    Backend -->|"PutObject / S3Presigner"| StorageS3
    Backend -->|"JPA / JDBC"| Postgres["PostgreSQL (RDS / Local Container)"]
    Backend -->|"PutMetricData (UploadCount)"| CloudWatch["AWS CloudWatch"]
    Terraform["Terraform IaC (infra/)"] -.->|"Provisions"| WebsiteS3
    Terraform -.->|"Provisions"| StorageS3
    Terraform -.->|"Provisions"| SecretsMgr
    Terraform -.->|"Provisions"| CloudWatch
```

## Upload & Download Flow

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant UI as Angular Frontend (S3 Website)
    participant API as Spring Boot Backend
    participant SM as AWS Secrets Manager
    participant DB as PostgreSQL
    participant S3 as Private S3 Bucket
    participant CW as AWS CloudWatch

    API->>SM: GetSecretValue("doc-vault/db-credentials")
    SM-->>API: username, password, host, port, dbname

    User->>UI: Select or drop file
    UI->>API: POST /api/documents (multipart/form-data)
    API->>S3: PutObject(documents/<uuid>-<filename>)
    S3-->>API: ETag / 200 OK
    API->>DB: INSERT INTO documents (...)
    DB-->>API: Saved DocumentEntity
    API->>CW: PutMetricData(DocumentVault / UploadCount = 1)
    API-->>UI: 201 Created (DocumentResponse)

    User->>UI: Click Download
    UI->>API: GET /api/documents/{id}/download
    API->>DB: SELECT * FROM documents WHERE id = ?
    DB-->>API: DocumentEntity (s3_key, name)
    API->>S3: S3Presigner.presignGetObject(15 min)
    S3-->>API: Presigned URL
    API-->>UI: 200 OK (PresignedDownloadResponse)
    UI->>S3: GET <presignedUrl>
    S3-->>User: File stream (Content-Disposition: attachment)
```

## Database Schema

```mermaid
erDiagram
    DOCUMENTS {
        uuid id PK
        varchar name "NOT NULL, max 255"
        varchar s3_key "NOT NULL, UNIQUE, max 512"
        varchar content_type "NOT NULL, max 128"
        bigint size_bytes "NOT NULL"
        timestamp upload_date "NOT NULL"
    }
```

## REST API Contracts

Base path: `/api/documents`

### `POST /api/documents`
Uploads a file (`multipart/form-data`, form field `file`, max `25MB`) to private S3, persists metadata in PostgreSQL, and emits `DocumentVault/UploadCount` to CloudWatch.

- **201 Created**
```json
{
  "id": "b6d0d5b8-5e1c-4d28-9f56-3b7e49e8a6b0",
  "name": "contract.pdf",
  "s3Key": "documents/9a12...-contract.pdf",
  "contentType": "application/pdf",
  "sizeBytes": 12480,
  "uploadDate": "2026-12-01T21:10:00Z"
}
```

### `GET /api/documents`
Returns all stored document metadata records ordered newest-first.

- **200 OK**: JSON array of `DocumentResponse` objects.

### `GET /api/documents/{id}/download`
Generates a short-lived presigned S3 `GET` URL (`15` minutes by default via `VAULT_PRESIGNED_URL_MINUTES`).

- **200 OK**
```json
{
  "documentId": "b6d0d5b8-5e1c-4d28-9f56-3b7e49e8a6b0",
  "name": "contract.pdf",
  "downloadUrl": "http://localhost:4566/doc-vault-documents/documents/9a12...-contract.pdf?...",
  "expiresInSeconds": 900
}
```

### Error Format (`400` / `404` / `500`)
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Document not found: b6d0d5b8-5e1c-4d28-9f56-3b7e49e8a6b0",
  "timestamp": "2026-12-01T21:10:05Z"
}
```

## Infrastructure Resources (`infra/`)

| File | Provisioned Resources |
| :--- | :--- |
| [infra/s3.tf](infra/s3.tf) | Private `doc-vault-documents` bucket (public access blocked + CORS) and public `doc-vault-frontend` static website bucket |
| [infra/secrets.tf](infra/secrets.tf) | `aws_secretsmanager_secret` (`doc-vault/db-credentials`) and JSON secret version with DB host, port, name, username, password |
| [infra/iam.tf](infra/iam.tf) | `aws_iam_policy` (`doc-vault-backend-policy`), `aws_iam_role` (`doc-vault-backend-role`), and policy attachment for S3, Secrets Manager, and CloudWatch |
| [infra/rds.tf](infra/rds.tf) | `aws_db_instance` PostgreSQL resource gated behind `var.enable_rds_resource` (`false` for LocalStack Community, `true` for LocalStack Pro / AWS) |

## Local Setup & Verification

### 1. Start LocalStack and PostgreSQL
```bash
docker compose -f docker-compose.yml up -d
```

### 2. Provision Infrastructure with Terraform
```bash
terraform -chdir=infra init
terraform -chdir=infra validate
terraform -chdir=infra apply -auto-approve
```

### 3. Build, Test, and Run the Backend
```bash
mvn -f backend/pom.xml test
mvn -f backend/pom.xml package -DskipTests
SERVER_PORT=8081 java -jar backend/target/doc-vault-backend-0.1.0.jar
```

> [!TIP]
> `SERVER_PORT` defaults to `8080`; pass `SERVER_PORT=8081` if port `8080` is occupied on your host. Use `MAVEN_OPTS="-Djava.net.preferIPv4Stack=true"` on hosts where IPv6 connections time out.

### 4. Test, Build, and Deploy the Frontend to S3
```bash
npm --prefix frontend ci
npm --prefix frontend test -- --watch=false --browsers=ChromeHeadless
npm --prefix frontend run build
API_BASE_URL="http://localhost:8081/api" ./scripts/deploy-frontend.sh
```

Access the deployed UI at `http://localhost:4566/doc-vault-frontend/index.html` or `http://doc-vault-frontend.s3-website.us-east-1.localhost.localstack.cloud:4566/`.

## Disaster Recovery Backup (`scripts/backup-s3.sh`)

Syncs the private `doc-vault-documents` bucket into a timestamped directory under `backups/<UTC_TIMESTAMP>/` (git-ignored):

```bash
./scripts/backup-s3.sh
```

Environment overrides: `AWS_ENDPOINT_URL`, `AWS_REGION`, `DOCUMENTS_BUCKET`, and `BACKUP_ROOT`.
