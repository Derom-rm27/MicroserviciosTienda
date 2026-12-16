\set ON_ERROR_STOP on
\getenv catalogo_password MANUFACTURA_CATALOGO_DB_PASSWORD

SELECT format('CREATE ROLE manufactura_catalogo LOGIN PASSWORD %L', :'catalogo_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'manufactura_catalogo')
\gexec

SELECT 'CREATE DATABASE ms_catalogo OWNER manufactura_catalogo'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ms_catalogo')
\gexec
