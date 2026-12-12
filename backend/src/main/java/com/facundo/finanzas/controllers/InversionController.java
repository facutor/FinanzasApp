package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.InversionesApi;
import com.facundo.autogen.finanzas.model.InversionDto;
import com.facundo.autogen.finanzas.model.InversionRequestDto;
import com.facundo.autogen.finanzas.model.MonedaDto;
import com.facundo.autogen.finanzas.model.TipoInversionDto;
import com.facundo.finanzas.converters.impl.InversionConverter;
import com.facundo.finanzas.services.InversionService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class InversionController implements InversionesApi {

    private final InversionService service;
    private final InversionConverter converter;

    @Override
    public ResponseEntity<InversionDto> crearInversion(InversionRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.convert(service.crear(converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<InversionDto> actualizarInversion(Long id, InversionRequestDto request) {
        return ResponseEntity.ok(converter.convert(service.actualizar(id, converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<Void> eliminarInversion(Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<InversionDto>> listarInversiones(@Nullable MonedaDto moneda,
                                                                @Nullable TipoInversionDto tipo,
                                                                Boolean soloActivas) {
        String codigoMoneda = moneda == null ? null : moneda.getValue();
        String codigoTipo = tipo == null ? null : tipo.getValue();
        return ResponseEntity.ok(service.listar(codigoMoneda, codigoTipo, soloActivas)
                .stream().map(converter::convert).toList());
    }

    @Override
    public ResponseEntity<InversionDto> obtenerInversion(Long id) {
        return ResponseEntity.ok(converter.convert(service.obtener(id)));
    }
}
