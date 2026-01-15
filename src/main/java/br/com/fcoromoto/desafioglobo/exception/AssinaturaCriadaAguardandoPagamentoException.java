package br.com.fcoromoto.desafioglobo.exception;

public class AssinaturaCriadaAguardandoPagamentoException extends RuntimeException {

    public AssinaturaCriadaAguardandoPagamentoException() {
        super("Usuário já possui uma assinatura criar e esta aguardando pagamento");
    }
}
