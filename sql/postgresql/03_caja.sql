\set ON_ERROR_STOP on
\getenv caja_password MANUFACTURA_CAJA_DB_PASSWORD

SELECT format('CREATE ROLE manufactura_caja LOGIN PASSWORD %L', :'caja_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'manufactura_caja')
\gexec

SELECT 'CREATE DATABASE ms_caja OWNER manufactura_caja'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ms_caja')
\gexec
