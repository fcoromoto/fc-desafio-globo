package br.com.fcoromoto.desafioglobo.exception;

public class CobrancaPagamentoCobrancaNaoPendenteException extends RuntimeException {
    public CobrancaPagamentoCobrancaNaoPendenteException() {
        super("Cobrança não está pendente.");
    }

    public CobrancaPagamentoCobrancaNaoPendenteException(String message) {
        super(message);
    }

    public CobrancaPagamentoCobrancaNaoPendenteException(String message, Throwable cause) {
        super(message, cause);
    }
}

