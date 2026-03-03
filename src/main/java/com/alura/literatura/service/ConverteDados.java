package com.alura.literatura.service;

import com.alura.literatura.exception.JsonConversaoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ConverteDados {

    private final ObjectMapper mapper = new ObjectMapper();

    public <T> T obterDados(String json, Class<T> classe) {
        try {
            return mapper.readValue(json, classe);
        } catch (JsonProcessingException e) {
            throw new JsonConversaoException("Erro ao converter JSON: " + e.getMessage(), e);
        }
    }
}
