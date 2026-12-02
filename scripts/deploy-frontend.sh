#!/usr/bin/env bash
set -euo pipefail

# Build the Angular application and sync static assets to the LocalStack/AWS S3 website bucket.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
FRONTEND_DIR="${REPO_ROOT}/frontend"
RUNTIME_CONFIG_FILE="${FRONTEND_DIR}/public/runtime-config.js"

AWS_ENDPOINT_URL="${AWS_ENDPOINT_URL:-http://localhost:4566}"
AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID:-test}"
AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY:-test}"
WEBSITE_BUCKET="${WEBSITE_BUCKET:-doc-vault-frontend}"
API_BASE_URL="${API_BASE_URL:-}"

export AWS_ACCESS_KEY_ID AWS_SECRET_ACCESS_KEY AWS_DEFAULT_REGION="${AWS_REGION}"

cleanup_runtime_config() {
  cat <<'EOF' > "${RUNTIME_CONFIG_FILE}"
// Optional runtime overrides written during deployment (e.g. API_BASE_URL).
window.__DOC_VAULT_CONFIG__ = window.__DOC_VAULT_CONFIG__ || {};
EOF
}

if [[ -n "${API_BASE_URL}" ]]; then
  trap cleanup_runtime_config EXIT
  cat <<EOF > "${RUNTIME_CONFIG_FILE}"
window.__DOC_VAULT_CONFIG__ = { apiBaseUrl: "${API_BASE_URL}" };
EOF
fi

echo "Building Angular frontend in ${FRONTEND_DIR}..."
npm --prefix "${FRONTEND_DIR}" run build

DIST_DIR="${FRONTEND_DIR}/dist/frontend/browser"
if [[ ! -d "${DIST_DIR}" ]]; then
  DIST_DIR="${FRONTEND_DIR}/dist/frontend"
fi

if [[ ! -f "${DIST_DIR}/index.html" ]]; then
  echo "ERROR: Built index.html not found under ${DIST_DIR}." >&2
  exit 1
fi

echo "Syncing ${DIST_DIR} to s3://${WEBSITE_BUCKET} (endpoint: ${AWS_ENDPOINT_URL})..."
aws --endpoint-url="${AWS_ENDPOINT_URL}" s3 sync "${DIST_DIR}" "s3://${WEBSITE_BUCKET}" --delete

echo "Frontend deployed: ${AWS_ENDPOINT_URL}/${WEBSITE_BUCKET}/index.html"
