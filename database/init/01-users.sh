#!/usr/bin/env bash
set -euo pipefail
for domain in auth customer product application servicing; do
  variable="${domain^^}_DB_PASSWORD"
  password="${!variable}"
  [[ "$password" =~ ^[A-Za-z0-9]{32,128}$ ]] || { echo 'Database passwords must be 32–128 alphanumeric characters' >&2; exit 1; }
  MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot <<SQL
CREATE DATABASE IF NOT EXISTS loanflow_${domain}_db CHARACTER SET utf8mb4;
CREATE USER 'lf_${domain}'@'%' IDENTIFIED BY '$password';
GRANT SELECT, INSERT, UPDATE, DELETE ON loanflow_${domain}_db.* TO 'lf_${domain}'@'%';
SQL
done
