package br.com.fcoromoto.desafioglobo.exception;

public class CobrancaPagamentoSistemaIndisponivelException extends RuntimeException {
    public CobrancaPagamentoSistemaIndisponivelException() {
        super("Assinatura cancela, sistema indisponivel.");
    }

    public CobrancaPagamentoSistemaIndisponivelException(String message) {
        super(message);
    }

    public CobrancaPagamentoSistemaIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}

