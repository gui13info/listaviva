#!/bin/sh
# O entrypoint oficial executa este script durante a criação do volume.
psql -X --set=ON_ERROR_STOP=1 --username="$POSTGRES_USER" --dbname="$POSTGRES_DB" <<'SQL'
\getenv db_name POSTGRES_DB
\getenv migrator_password MIGRATOR_PASSWORD
\getenv app_password APP_PASSWORD
BEGIN;
CREATE ROLE listaviva_migrator LOGIN PASSWORD :'migrator_password';
CREATE ROLE listaviva_app LOGIN PASSWORD :'app_password';
REVOKE ALL ON DATABASE :"db_name" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"db_name" TO listaviva_migrator, listaviva_app;
CREATE SCHEMA listaviva AUTHORIZATION listaviva_migrator;
GRANT USAGE ON SCHEMA listaviva TO listaviva_app;
COMMIT;
SQL
