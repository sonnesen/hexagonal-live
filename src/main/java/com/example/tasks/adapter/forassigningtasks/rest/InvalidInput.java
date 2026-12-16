package com.example.tasks.adapter.forassigningtasks.rest;

import java.util.function.Supplier;

/**
 * Entrada HTTP inválida: o único erro que o adaptador REST responde com 400.
 * Um IllegalArgumentException que nasce depois, dentro do caso de uso, é
 * defeito do servidor e fica para o tratamento padrão (500, sem detalhe).
 */
class InvalidInput extends RuntimeException {

    InvalidInput(String message) {
        super(message);
    }

    private InvalidInput(String message, Throwable cause) {
        super(message, cause);
    }

    /** Converte a entrada num tipo do hexágono; recusa como entrada inválida o que ele rejeitar. */
    static <T> T convert(Supplier<T> conversion) {
        try {
            return conversion.get();
        } catch (IllegalArgumentException e) {
            throw new InvalidInput(e.getMessage(), e);
        }
    }
}
