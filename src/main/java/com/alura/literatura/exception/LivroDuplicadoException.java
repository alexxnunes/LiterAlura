package com.alura.literatura.exception;

public class LivroDuplicadoException extends RuntimeException {

    public LivroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
