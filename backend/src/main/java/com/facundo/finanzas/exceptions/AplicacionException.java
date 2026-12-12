package com.facundo.finanzas.exceptions;

import org.springframework.http.HttpStatus;

public abstract class AplicacionException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    protected AplicacionException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }
}