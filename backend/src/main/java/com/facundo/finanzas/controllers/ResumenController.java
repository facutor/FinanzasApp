package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.ResumenApi;
import com.facundo.autogen.finanzas.model.ProyeccionAhorroDto;
import com.facundo.autogen.finanzas.model.ResumenMensualDto;
import com.facundo.autogen.finanzas.model.ResumenPatrimonioDto;
import com.facundo.finanzas.services.ResumenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class ResumenController implements ResumenApi {

    private final ResumenService service;

    @Override
    public ResponseEntity<ResumenMensualDto> obtenerResumenMensual(@Nullable LocalDate desde, Integer meses) {
        return ResponseEntity.ok(service.obtenerResumenMensual(desde, meses));
    }

    @Override
    public ResponseEntity<ResumenPatrimonioDto> obtenerResumenPatrimonio() {
        return ResponseEntity.ok(service.obtenerResumenPatrimonio());
    }

    @Override
    public ResponseEntity<ProyeccionAhorroDto> obtenerProyeccionAhorro(@Nullable Integer meses,
                                                                       @Nullable BigDecimal aporteMensualUsd) {
        return ResponseEntity.ok(service.obtenerProyeccionAhorro(meses, aporteMensualUsd));
    }
}
