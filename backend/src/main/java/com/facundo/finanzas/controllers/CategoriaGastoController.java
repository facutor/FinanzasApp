package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.CategoriasGastoApi;
import com.facundo.autogen.finanzas.model.CategoriaGastoDto;
import com.facundo.autogen.finanzas.model.CategoriaGastoRequestDto;
import com.facundo.finanzas.converters.impl.CategoriaGastoConverter;
import com.facundo.finanzas.services.CategoriaGastoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoriaGastoController implements CategoriasGastoApi {

    private final CategoriaGastoService service;
    private final CategoriaGastoConverter converter;

    @Override
    public ResponseEntity<CategoriaGastoDto> crearCategoriaGasto(CategoriaGastoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.convert(service.crear(converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<CategoriaGastoDto> actualizarCategoriaGasto(Long id, CategoriaGastoRequestDto request) {
        return ResponseEntity.ok(converter.convert(service.actualizar(id, converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<Void> eliminarCategoriaGasto(Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<CategoriaGastoDto>> listarCategoriasGasto(Boolean soloActivas) {
        return ResponseEntity.ok(converter.convertList(service.listar(soloActivas)));
    }

    @Override
    public ResponseEntity<CategoriaGastoDto> obtenerCategoriaGasto(Long id) {
        return ResponseEntity.ok(converter.convert(service.obtener(id)));
    }
}
