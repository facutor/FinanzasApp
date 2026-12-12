package com.facundo.finanzas.exceptions;

import org.springframework.http.HttpStatus;

/** El recurso pedido no existe (404). */
public class RecursoNoEncontradoException extends AplicacionException {
    public RecursoNoEncontradoException(String mensaje) {
        super(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }
}