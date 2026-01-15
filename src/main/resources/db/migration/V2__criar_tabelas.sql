-- V2__create_tables.sql
-- Criação das tabelas do domínio do desafio (assinaturas + renovação + tentativas)
-- Schema alvo: desafio_globo

SET search_path TO desafio_globo;

-- =========================
-- 1) USUÁRIOS
-- =========================
CREATE TABLE IF NOT EXISTS usuarios (
                                        id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    nome            varchar(200) NOT NULL,
    email           varchar(320) NOT NULL,
    documento       varchar(50),
    criado_em       timestamptz NOT NULL DEFAULT now(),
    atualizado_em   timestamptz NOT NULL DEFAULT now()
    );

CREATE UNIQUE INDEX IF NOT EXISTS ux_usuarios_email
    ON usuarios (email);

-- Se documento for informado, você pode querer impedir duplicidade
CREATE UNIQUE INDEX IF NOT EXISTS ux_usuarios_documento
    ON usuarios (documento)
    WHERE documento IS NOT NULL;


-- =========================
-- 2) PLANOS
-- =========================
CREATE TABLE IF NOT EXISTS planos (
                                      id                      uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo                  varchar(30) NOT NULL, -- BASICO | PREMIUM | FAMILIA
    valor_mensal_centavos   integer NOT NULL CHECK (valor_mensal_centavos > 0),
    ativo                   boolean NOT NULL DEFAULT true,
    criado_em               timestamptz NOT NULL DEFAULT now()
    );

CREATE UNIQUE INDEX IF NOT EXISTS ux_planos_codigo
    ON planos (codigo);


-- =========================
-- 3) ASSINATURAS
-- =========================
CREATE TABLE IF NOT EXISTS assinaturas (
                                           id                              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id                      uuid NOT NULL,
    plano_id                        uuid NOT NULL,

    data_inicio                     date NOT NULL,
    data_expiracao                  date NOT NULL,

    status                          text NOT NULL,
    cancelada_em                    timestamptz,
    motivo_suspensao                text,

    falhas_renovacao_consecutivas   integer NOT NULL DEFAULT 0 CHECK (falhas_renovacao_consecutivas >= 0),
    versao                          integer NOT NULL DEFAULT 0,

    criado_em                       timestamptz NOT NULL DEFAULT now(),
    atualizado_em                   timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_assinaturas_usuario
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id),

    CONSTRAINT fk_assinaturas_plano
    FOREIGN KEY (plano_id) REFERENCES planos(id),

    CONSTRAINT ck_assinaturas_status
    CHECK (status IN ('ATIVA', 'SUSPENSA', 'CANCELADA', 'AGUARDANDO_PAGAMENTO')),

    CONSTRAINT ck_assinaturas_cancelada_em
    CHECK (
(status <> 'CANCELADA' AND cancelada_em IS NULL)
    OR
(status = 'CANCELADA' AND cancelada_em IS NOT NULL)
    )
    );

-- Uma assinatura ATIVA por usuário
CREATE UNIQUE INDEX IF NOT EXISTS ux_assinaturas_usuario_ativa
    ON assinaturas (usuario_id)
    WHERE status = 'ATIVA';

-- Nova regra: Uma assinatura AGUARDANDO_PAGAMENTO por usuário
CREATE UNIQUE INDEX IF NOT EXISTS ux_assinaturas_usuario_aguardando_pagamento
    ON assinaturas (usuario_id)
    WHERE status = 'AGUARDANDO_PAGAMENTO';

-- Índice essencial para o job/scheduler (buscar assinaturas vencendo no dia)
CREATE INDEX IF NOT EXISTS ix_assinaturas_status_data_expiracao
    ON assinaturas (status, data_expiracao);

CREATE INDEX IF NOT EXISTS ix_assinaturas_usuario
    ON assinaturas (usuario_id);


-- =========================
-- 4) COBRANÇAS (uma por ciclo mensal)
-- =========================
CREATE TABLE IF NOT EXISTS cobrancas (
                                         id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    assinatura_id   uuid NOT NULL,

    -- Competência do ciclo (ex.: 2026-01-01 para Jan/2026)
    competencia     date NOT NULL,

    valor_centavos  integer NOT NULL CHECK (valor_centavos > 0),
    vencimento_em   date NOT NULL,

    status          text NOT NULL,
    pago_em         timestamptz,

    criado_em       timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_cobrancas_assinatura
    FOREIGN KEY (assinatura_id) REFERENCES assinaturas(id) ON DELETE CASCADE,

    CONSTRAINT ck_cobrancas_status
    CHECK (status IN ('PENDENTE', 'PAGO', 'FALHOU', 'CANCELADO')),

    CONSTRAINT ck_cobrancas_pago_em
    CHECK (
(status <> 'PAGO' AND pago_em IS NULL)
    OR
(status = 'PAGO' AND pago_em IS NOT NULL)
    )
    );

-- Impede duplicar cobrança do mesmo ciclo para a mesma assinatura
CREATE UNIQUE INDEX IF NOT EXISTS ux_cobrancas_assinatura_competencia
    ON cobrancas (assinatura_id, competencia);

CREATE INDEX IF NOT EXISTS ix_cobrancas_vencimento_status
    ON cobrancas (vencimento_em, status);

CREATE INDEX IF NOT EXISTS ix_cobrancas_assinatura
    ON cobrancas (assinatura_id);


-- =========================
-- 5) TENTATIVAS DE PAGAMENTO
-- =========================
CREATE TABLE IF NOT EXISTS pagamento_tentativas (
                                                    id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    cobranca_id     uuid NOT NULL,

    numero_tentativa integer NOT NULL CHECK (numero_tentativa >= 1),
    status          text NOT NULL, -- SUCESSO | FALHA

    erro_codigo     text,
    erro_mensagem   text,

    provedor        text,
    correlation_id  text,

    processada_em   timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_tentativas_cobranca
    FOREIGN KEY (cobranca_id) REFERENCES cobrancas(id) ON DELETE CASCADE,

    CONSTRAINT ck_tentativas_status
    CHECK (status IN ('SUCESSO', 'FALHA'))
    );

-- Evita duplicidade de tentativa 1/2/3 por concorrência
CREATE UNIQUE INDEX IF NOT EXISTS ux_tentativas_cobranca_numero
    ON pagamento_tentativas (cobranca_id, numero_tentativa);

CREATE INDEX IF NOT EXISTS ix_tentativas_cobranca
    ON pagamento_tentativas (cobranca_id);

CREATE INDEX IF NOT EXISTS ix_tentativas_processada_em
    ON pagamento_tentativas (processada_em);


-- =========================
-- 6) EVENTOS DE ASSINATURA (auditoria)
-- =========================
CREATE TABLE IF NOT EXISTS assinatura_eventos (
                                                  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    assinatura_id   uuid NOT NULL,

    tipo            text NOT NULL, -- CRIADA | RENOVADA | SUSPENSA | CANCELADA | REATIVADA
    detalhes        jsonb,

    criado_em       timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT fk_eventos_assinatura
    FOREIGN KEY (assinatura_id) REFERENCES assinaturas(id) ON DELETE CASCADE,

    CONSTRAINT ck_eventos_tipo
    CHECK (tipo IN ('CRIADA_AGUARDANDO_PAGAMENTO', 'CRIADA', 'RENOVADA', 'SUSPENSA', 'CANCELADA', 'REATIVADA'))
    );

CREATE INDEX IF NOT EXISTS ix_eventos_assinatura_criado_em
    ON assinatura_eventos (assinatura_id, criado_em);


-- =========================
-- 7) LOCK / IDEMPOTÊNCIA DE RENOVAÇÃO
-- =========================
CREATE TABLE IF NOT EXISTS renovacao_lock (
                                              assinatura_id    uuid NOT NULL,
                                              data_vencimento  date NOT NULL,
                                              criado_em        timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT pk_renovacao_lock
    PRIMARY KEY (assinatura_id, data_vencimento),

    CONSTRAINT fk_renovacao_lock_assinatura
    FOREIGN KEY (assinatura_id) REFERENCES assinaturas(id) ON DELETE CASCADE
    );
