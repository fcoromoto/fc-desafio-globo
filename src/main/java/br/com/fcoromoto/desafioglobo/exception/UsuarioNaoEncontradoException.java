package br.com.fcoromoto.desafioglobo.exception;


import java.util.UUID;

public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException(UUID usuarioId) {
        super("Usuário não encontrado para o id: " + usuarioId);
    }
}
