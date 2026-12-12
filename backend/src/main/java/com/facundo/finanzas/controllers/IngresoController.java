package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.IngresosApi;
import com.facundo.autogen.finanzas.model.IngresoDto;
import com.facundo.finanzas.converters.impl.IngresoConverter;
import com.facundo.finanzas.models.Ingreso;
import com.facundo.finanzas.services.IngresoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class IngresoController implements IngresosApi {

    private final IngresoService ingresoService;
    private final IngresoConverter ingresoConverter;

    @Override
    public ResponseEntity<List<IngresoDto>> listarIngresos(LocalDate desde, LocalDate hasta) {
        List<IngresoDto> ingresos = ingresoService.listar(desde, hasta).stream()
                .map(ingresoConverter::convert)
                .toList();
        return ResponseEntity.ok(ingresos);
    }

    @Override
    public ResponseEntity<IngresoDto> obtenerIngreso(Long id) {
        return ResponseEntity.ok(ingresoConverter.convert(ingresoService.obtener(id)));
    }

    @Override
    public ResponseEntity<IngresoDto> crearIngreso(IngresoDto request) {
        Ingreso creado = ingresoService.crear(ingresoConverter.unconvert(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(ingresoConverter.convert(creado));
    }

    @Override
    public ResponseEntity<IngresoDto> actualizarIngreso(Long id, IngresoDto request) {
        Ingreso actualizado = ingresoService.actualizar(id, ingresoConverter.unconvert(request));
        return ResponseEntity.ok(ingresoConverter.convert(actualizado));
    }

    @Override
    public ResponseEntity<Void> eliminarIngreso(Long id) {
        ingresoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}