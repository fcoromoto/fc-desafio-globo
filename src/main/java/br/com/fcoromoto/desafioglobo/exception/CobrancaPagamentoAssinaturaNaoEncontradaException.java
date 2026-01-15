package br.com.fcoromoto.desafioglobo.exception;

public class CobrancaPagamentoAssinaturaNaoEncontradaException extends RuntimeException {
    public CobrancaPagamentoAssinaturaNaoEncontradaException() {
        super("Assinatura não encontrada.");
    }

    public CobrancaPagamentoAssinaturaNaoEncontradaException(String message) {
        super(message);
    }

    public CobrancaPagamentoAssinaturaNaoEncontradaException(String message, Throwable cause) {
        super(message, cause);
    }
}

