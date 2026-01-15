package br.com.fcoromoto.desafioglobo.exception;

import java.util.UUID;

public class AssinaturaNaoEncontradaException extends RuntimeException {

    public AssinaturaNaoEncontradaException(UUID id) {
        super("Assinatura não encontrada: " + id);
    }
}
