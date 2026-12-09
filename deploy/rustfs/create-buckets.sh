#!/usr/bin/env bash
# Cria os buckets do RustFS usados pelos serviços. Roda no container rustfs-buckets
# (imagem amazon/aws-cli) depois que o RustFS fica saudável.
# Idempotente: bucket que já existe é mantido como está.
set -euo pipefail

endpoint="${RUSTFS_ENDPOINT:-http://rustfs:9000}"
buckets=("${RUSTFS_BUCKET_RECEIPTS:?defina RUSTFS_BUCKET_RECEIPTS}")

# A AWS CLI lê as credenciais destas variáveis; a região é obrigatória, mas o RustFS a ignora
export AWS_ACCESS_KEY_ID="${RUSTFS_ACCESS_KEY:?defina RUSTFS_ACCESS_KEY}"
export AWS_SECRET_ACCESS_KEY="${RUSTFS_SECRET_KEY:?defina RUSTFS_SECRET_KEY}"
export AWS_DEFAULT_REGION="us-east-1"

for bucket in "${buckets[@]}"; do
  if aws --endpoint-url "$endpoint" s3api head-bucket --bucket "$bucket" >/dev/null 2>&1; then
    echo "Bucket already exists: $bucket"
  else
    aws --endpoint-url "$endpoint" s3api create-bucket --bucket "$bucket" >/dev/null
    echo "Bucket created: $bucket"
  fi
done

echo "RustFS buckets ready"
