package br.com.fcoromoto.desafioglobo.exception;

import java.util.UUID;

public class CobrancaNaoEncontradaException extends RuntimeException {
    public CobrancaNaoEncontradaException(UUID cobrancaId) {
        super("Cobrança não encontrada: " + cobrancaId);
    }
}
