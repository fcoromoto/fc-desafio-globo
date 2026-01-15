package br.com.fcoromoto.desafioglobo.exception;

public class CobrancaPagamentoCobrancaNaoEncontradaException extends RuntimeException {
    public CobrancaPagamentoCobrancaNaoEncontradaException() {
        super("Cobrança não encontrada.");
    }

    public CobrancaPagamentoCobrancaNaoEncontradaException(String message) {
        super(message);
    }

    public CobrancaPagamentoCobrancaNaoEncontradaException(String message, Throwable cause) {
        super(message, cause);
    }
}

