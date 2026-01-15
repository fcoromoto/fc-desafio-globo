package br.com.fcoromoto.desafioglobo.exception;

public class AssinaturaAtivaExistenteException extends RuntimeException {

    public AssinaturaAtivaExistenteException() {
        super("Usuário já possui uma assinatura ativa");
    }
}
