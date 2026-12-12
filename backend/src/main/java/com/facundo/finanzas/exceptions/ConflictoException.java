package com.facundo.finanzas.exceptions;

import org.springframework.http.HttpStatus;

/** La operación entra en conflicto con un recurso existente (409). */
public class ConflictoException extends AplicacionException {
    public ConflictoException(String mensaje) {
        super(HttpStatus.CONFLICT, "CONFLICTO_DATOS", mensaje);
    }
}
