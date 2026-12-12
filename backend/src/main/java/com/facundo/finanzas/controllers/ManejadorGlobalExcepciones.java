package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.model.ErrorDto;
import com.facundo.finanzas.exceptions.AplicacionException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones extends ResponseEntityExceptionHandler {

    // Excepciones propias: 404, 400 y 409
    @ExceptionHandler(AplicacionException.class)
    public ResponseEntity<ErrorDto> manejarAplicacion(AplicacionException e) {
        return ResponseEntity.status(e.getStatus())
                .body(error(e.getCodigo(), e.getMessage(), null));
    }

    // Red de seguridad: UNIQUE, FK o CHECK de la base (por ejemplo dos altas simultáneas)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDto> manejarIntegridad(DataIntegrityViolationException e) {
        log.warn("Violación de integridad: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error("CONFLICTO_DATOS", "La operación entra en conflicto con datos existentes", null));
    }

    // Cualquier otro error: se registra completo, pero no se expone al cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> manejarInesperado(Exception e) {
        log.error("Error inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error("ERROR_INTERNO", "Ocurrió un error inesperado", null));
    }

    // Errores de Spring MVC (400, 404 de ruta, 405, 415, etc.): mismo formato que los demás
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        ErrorDto error;
        if (ex instanceof MethodArgumentNotValidException m) {
            List<String> detalles = m.getBindingResult().getFieldErrors().stream()
                    .map(f -> f.getField() + ": " + f.getDefaultMessage())
                    .toList();
            error = error("VALIDACION", "Hay datos inválidos en la solicitud", detalles);
        } else if (ex instanceof HandlerMethodValidationException h) {
            List<String> detalles = h.getAllErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .toList();
            error = error("VALIDACION", "Hay datos inválidos en la solicitud", detalles);
        } else if (ex instanceof HttpMessageNotReadableException) {
            error = error("JSON_INVALIDO", "El cuerpo de la solicitud no se pudo leer", null);
        } else {
            error = error("SOLICITUD_INVALIDA", "No se pudo procesar la solicitud", null);
        }
        return ResponseEntity.status(statusCode).headers(headers).body(error);
    }

    private ErrorDto error(String codigo, String mensaje, List<String> detalles) {
        return new ErrorDto().codigo(codigo).mensaje(mensaje).detalles(detalles);
    }
}