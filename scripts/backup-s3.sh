#!/usr/bin/env bash
set -euo pipefail

# Disaster Recovery script: mirror the private S3 document bucket into a timestamped local directory.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

AWS_ENDPOINT_URL="${AWS_ENDPOINT_URL:-http://localhost:4566}"
AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID:-test}"
AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY:-test}"
DOCUMENTS_BUCKET="${DOCUMENTS_BUCKET:-doc-vault-documents}"
BACKUP_ROOT="${BACKUP_ROOT:-${REPO_ROOT}/backups}"
TIMESTAMP="$(date -u +%Y%m%dT%H%M%SZ)"
TARGET_DIR="${BACKUP_ROOT}/${TIMESTAMP}"

export AWS_ACCESS_KEY_ID AWS_SECRET_ACCESS_KEY AWS_DEFAULT_REGION="${AWS_REGION}"

mkdir -p "${TARGET_DIR}"

echo "Backing up s3://${DOCUMENTS_BUCKET} (endpoint: ${AWS_ENDPOINT_URL}) to ${TARGET_DIR}..."
aws --endpoint-url="${AWS_ENDPOINT_URL}" s3 sync "s3://${DOCUMENTS_BUCKET}" "${TARGET_DIR}"

FILE_COUNT="$(find "${TARGET_DIR}" -type f | wc -l | tr -d ' ')"
echo "Backup complete: ${FILE_COUNT} file(s) saved in ${TARGET_DIR}"
