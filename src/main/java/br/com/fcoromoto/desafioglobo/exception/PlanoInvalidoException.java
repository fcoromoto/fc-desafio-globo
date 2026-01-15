package br.com.fcoromoto.desafioglobo.exception;

public class PlanoInvalidoException extends RuntimeException {

    public PlanoInvalidoException(String codigo) {
        super("Plano inválido: " + codigo);
    }
}
