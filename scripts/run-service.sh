#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; source .env; set +a
case "${1:-}" in
  auth-service) export DB_PASSWORD="$AUTH_DB_PASSWORD";;
  customer-service) export DB_PASSWORD="$CUSTOMER_DB_PASSWORD";;
  loan-product-service) export DB_PASSWORD="$PRODUCT_DB_PASSWORD";;
  loan-application-service) export DB_PASSWORD="$APPLICATION_DB_PASSWORD";;
  loan-servicing-service) export DB_PASSWORD="$SERVICING_DB_PASSWORD";;
  service-registry|api-gateway) ;;
  *) echo 'Pass a backend service directory name' >&2; exit 2;;
esac
export JWT_PUBLIC_KEY="file:$PWD/.local/keys/public.pem" JWT_PRIVATE_KEY="file:$PWD/.local/keys/private.pem"
exec java -Xms48m -Xmx192m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -jar "backend/$1/target/$1-1.0.0.jar"
