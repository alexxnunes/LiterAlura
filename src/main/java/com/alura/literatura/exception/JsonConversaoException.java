package com.alura.literatura.exception;

public class JsonConversaoException extends RuntimeException {

    public JsonConversaoException(String mensagem) {
        super(mensagem);
    }

    public JsonConversaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
