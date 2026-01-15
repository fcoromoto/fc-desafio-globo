CREATE SCHEMA IF NOT EXISTS desafio_globo;
CREATE SCHEMA IF NOT EXISTS desafio_globo_migration;

-- Garante que as migrations seguintes criem tabelas nesse schema
SET search_path TO desafio_globo;

-- Extensão (por database)
CREATE EXTENSION IF NOT EXISTS pgcrypto;
