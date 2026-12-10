#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source .env
case "${1:-}" in
  auth-service) export DB_PASSWORD="$AUTH_DB_PASSWORD" ADMIN_PASSWORD OFFICER_PASSWORD JWT_PRIVATE_KEY="file:$PWD/.local/keys/private.pem";;
  customer-service) export DB_PASSWORD="$CUSTOMER_DB_PASSWORD" INTERNAL_TOKEN;;
  loan-product-service) export DB_PASSWORD="$PRODUCT_DB_PASSWORD" INTERNAL_TOKEN;;
  loan-application-service) export DB_PASSWORD="$APPLICATION_DB_PASSWORD" INTERNAL_TOKEN;;
  loan-servicing-service) export DB_PASSWORD="$SERVICING_DB_PASSWORD" INTERNAL_TOKEN;;
  service-registry|api-gateway) ;;
  *) echo 'Pass a backend service directory name' >&2; exit 2;;
esac
export JWT_PUBLIC_KEY="file:$PWD/.local/keys/public.pem"
exec java -Xms48m -Xmx192m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -jar "backend/$1/target/$1-1.0.0.jar"
