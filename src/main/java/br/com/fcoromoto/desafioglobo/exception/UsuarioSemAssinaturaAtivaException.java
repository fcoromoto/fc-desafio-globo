package br.com.fcoromoto.desafioglobo.exception;

import java.util.UUID;

public class UsuarioSemAssinaturaAtivaException extends RuntimeException {
    public UsuarioSemAssinaturaAtivaException(UUID usuarioId) {
        super("Usuário não possui assinatura ativa. usuarioId=" + usuarioId);
    }
}
