package com.alura.literatura.exception;

public class ApiConexaoException extends RuntimeException {

    public ApiConexaoException(String mensagem) {
        super(mensagem);
    }

    public ApiConexaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
