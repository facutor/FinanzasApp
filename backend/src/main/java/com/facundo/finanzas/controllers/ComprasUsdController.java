package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.ComprasUsdApi;
import com.facundo.autogen.finanzas.model.CompraUsdDto;
import com.facundo.autogen.finanzas.model.CompraUsdRequestDto;
import com.facundo.autogen.finanzas.model.ResumenComprasUsdDto;
import com.facundo.finanzas.converters.impl.CompraUsdConverter;
import com.facundo.finanzas.models.CompraUsd;
import com.facundo.finanzas.services.ComprasUSDService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ComprasUsdController implements ComprasUsdApi {

    private final ComprasUSDService service;
    private final CompraUsdConverter converter;

    @Override
    public ResponseEntity<CompraUsdDto> crearCompraUsd(CompraUsdRequestDto request) {
        CompraUsd creada = service.crear(converter.convertRequest(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.convert(creada));
    }

    @Override
    public ResponseEntity<CompraUsdDto> actualizarCompraUsd(Long id, CompraUsdRequestDto request) {
        return ResponseEntity.ok(converter.convert(service.actualizar(id, converter.convertRequest(request))));
    }

    @Override
    public ResponseEntity<Void> eliminarCompraUsd(Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<CompraUsdDto>> listarComprasUsd(@Nullable LocalDate desde, @Nullable LocalDate hasta,
                                                               @Nullable Long inversionId) {
        return ResponseEntity.ok(converter.convertList(service.listar(desde, hasta, inversionId)));
    }

    @Override
    public ResponseEntity<CompraUsdDto> obtenerCompraUsd(Long id) {
        return ResponseEntity.ok(converter.convert(service.obtener(id)));
    }

    @Override
    public ResponseEntity<ResumenComprasUsdDto> obtenerResumenComprasUsd(@Nullable LocalDate desde,
                                                                          @Nullable LocalDate hasta) {
        List<CompraUsd> compras = service.listar(desde, hasta, null);
        BigDecimal totalUsd = compras.stream().map(CompraUsd::getUsdComprados).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalArs = compras.stream()
                .map(compra -> compra.getUsdComprados().multiply(compra.getCotizacionCompra()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedio = totalUsd.signum() == 0 ? BigDecimal.ZERO : totalArs.divide(totalUsd, 4, RoundingMode.HALF_UP);
        return ResponseEntity.ok(new ResumenComprasUsdDto()
                .totalUsdComprados(totalUsd)
                .totalCostoArs(totalArs)
                .cotizacionPromedio(promedio));
    }

}
