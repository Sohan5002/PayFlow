#!/usr/bin/env bash
# Creates one database per service and two login roles for each:
#   <service>_migrator  owns the database and will run schema migrations
#   <service>_app       used by the running service; limited to data access (no DDL)
#
# The official postgres image runs this once, the first time the data volume is empty.
# To re-run it, remove the volume:  docker compose -f infrastructure/docker/docker-compose.yml down -v
set -euo pipefail

provision_service() {
  local service="$1"
  local app_table_privileges="$2"
  local prefix
  prefix="$(printf '%s' "$service" | tr '[:lower:]' '[:upper:]')"
  local migrator_password_var="${prefix}_DB_MIGRATOR_PASSWORD"
  local app_password_var="${prefix}_DB_APP_PASSWORD"

  : "${!migrator_password_var:?${migrator_password_var} must be set}"
  : "${!app_password_var:?${app_password_var} must be set}"

  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -v db="${service}_db" \
    -v migrator="${service}_migrator" \
    -v app="${service}_app" \
    -v migrator_password="${!migrator_password_var}" \
    -v app_password="${!app_password_var}" \
    -v app_table_privileges="$app_table_privileges" <<'SQL'
CREATE ROLE :"migrator" LOGIN PASSWORD :'migrator_password';
CREATE ROLE :"app" LOGIN PASSWORD :'app_password';
CREATE DATABASE :"db" OWNER :"migrator";
REVOKE ALL ON DATABASE :"db" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"db" TO :"app";

\connect :"db"

GRANT USAGE ON SCHEMA public TO :"app";
-- Tables and sequences created later by the migrator are automatically usable by the app role.
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrator" IN SCHEMA public
  GRANT :app_table_privileges ON TABLES TO :"app";
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrator" IN SCHEMA public
  GRANT USAGE, SELECT ON SEQUENCES TO :"app";
SQL
}

provision_service auth "SELECT, INSERT, UPDATE, DELETE"
provision_service wallet "SELECT, INSERT, UPDATE, DELETE"
# The ledger is append-only: its runtime role can read and insert but never update or delete.
provision_service ledger "SELECT, INSERT"
provision_service transaction "SELECT, INSERT, UPDATE, DELETE"
