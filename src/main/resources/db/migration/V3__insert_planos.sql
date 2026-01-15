SET search_path TO desafio_globo;

INSERT INTO planos (codigo, valor_mensal_centavos, ativo)
VALUES
    ('BASICO',  1990, true),
    ('PREMIUM', 3990, true),
    ('FAMILIA', 5990, true)
    ON CONFLICT (codigo) DO UPDATE
                                SET
                                    valor_mensal_centavos = EXCLUDED.valor_mensal_centavos,
                                ativo = EXCLUDED.ativo;
