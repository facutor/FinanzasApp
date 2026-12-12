package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.GastosApi;
import com.facundo.autogen.finanzas.model.GastoDto;
import com.facundo.autogen.finanzas.model.GastoRequestDto;
import com.facundo.finanzas.converters.impl.GastoConverter;
import com.facundo.finanzas.services.GastoService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class GastoController implements GastosApi {

    private final GastoService service;
    private final GastoConverter converter;

    @Override
    public ResponseEntity<GastoDto> crearGasto(GastoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.convert(service.crear(converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<GastoDto> actualizarGasto(Long id, GastoRequestDto request) {
        return ResponseEntity.ok(converter.convert(service.actualizar(id, converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<Void> eliminarGasto(Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<GastoDto>> listarGastos(@Nullable LocalDate desde, @Nullable LocalDate hasta,
                                                       @Nullable Long categoriaId) {
        return ResponseEntity.ok(converter.convertList(service.listar(desde, hasta, categoriaId)));
    }

    @Override
    public ResponseEntity<GastoDto> obtenerGasto(Long id) {
        return ResponseEntity.ok(converter.convert(service.obtener(id)));
    }
}
