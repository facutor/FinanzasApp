package com.facundo.finanzas.exceptions;

import org.springframework.http.HttpStatus;

/** Los datos enviados no cumplen una regla de negocio (400). */
public class SolicitudInvalidaException extends AplicacionException {
    public SolicitudInvalidaException(String mensaje) {
        super(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", mensaje);
    }
}