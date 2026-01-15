package br.com.fcoromoto.desafioglobo.exception;

public class CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException extends RuntimeException {
    public CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException() {
        super("Assinatura não está aguardando pagamento.");
    }

    public CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException(String message) {
        super(message);
    }

    public CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException(String message, Throwable cause) {
        super(message, cause);
    }
}

