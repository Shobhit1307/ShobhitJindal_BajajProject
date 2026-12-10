#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077
mkdir -p .local/keys
if [[ ! -e .local/keys/private.pem && ! -e .local/keys/public.pem ]]; then
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out .local/keys/private.pem
  openssl pkey -in .local/keys/private.pem -pubout -out .local/keys/public.pem
fi
test -s .local/keys/private.pem && test -s .local/keys/public.pem || { echo 'Restore the matching local key pair.' >&2; exit 1; }
if [[ ! -e .env ]]; then
  for name in MYSQL_ROOT_PASSWORD AUTH_DB_PASSWORD CUSTOMER_DB_PASSWORD PRODUCT_DB_PASSWORD APPLICATION_DB_PASSWORD SERVICING_DB_PASSWORD INTERNAL_TOKEN ADMIN_PASSWORD OFFICER_PASSWORD GRAFANA_PASSWORD; do
    printf '%s=%s\n' "$name" "$(openssl rand -hex 24)"
  done > .env
fi
echo 'Local credentials and keys are ready. Existing files were preserved.'
