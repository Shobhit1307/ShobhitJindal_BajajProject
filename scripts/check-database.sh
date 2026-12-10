#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot --table' <<'SQL'
SELECT table_schema,table_name,engine FROM information_schema.tables WHERE LEFT(table_schema,9)='loanflow_' ORDER BY table_schema,table_name;
SELECT grantee,table_schema,GROUP_CONCAT(privilege_type ORDER BY privilege_type) AS grants_summary FROM information_schema.schema_privileges WHERE LEFT(table_schema,9)='loanflow_' GROUP BY grantee,table_schema;
SELECT COUNT(*) AS inconsistent_balances FROM loanflow_servicing_db.loan_accounts a WHERE a.outstanding <> (SELECT COALESCE(SUM(i.principal_part),0) FROM loanflow_servicing_db.installments i WHERE i.loan_id=a.id AND i.paid=0);
SQL
