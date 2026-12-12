package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.CompraUsdDto;
import com.facundo.autogen.finanzas.model.CompraUsdRequestDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.CompraUsd;
import com.facundo.finanzas.models.Inversion;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.stereotype.Component;

@Component
public class CompraUsdConverter extends ModelConverter<CompraUsdDto, CompraUsd> {

    @Override
    protected CompraUsdDto convertToDest(CompraUsd model) {
        CompraUsdDto dto = new CompraUsdDto();
        dto.setId(model.getId());
        dto.setFecha(model.getFecha());
        dto.setUsdComprados(model.getUsdComprados());
        dto.setCotizacionCompra(model.getCotizacionCompra());
        if (model.getUsdComprados() != null && model.getCotizacionCompra() != null) {
            dto.setCostoArs(model.getUsdComprados().multiply(model.getCotizacionCompra()));
        }
        dto.setInversionId(JsonNullable.of(model.getInversion() == null ? null : model.getInversion().getId()));
        dto.setInversionNombre(JsonNullable.of(model.getInversion() == null ? null : model.getInversion().getNombre()));
        return dto;
    }

    @Override
    protected CompraUsd convertFromDest(CompraUsdDto dto) {
        CompraUsd compra = new CompraUsd();
        compra.setId(dto.getId());
        compra.setFecha(dto.getFecha());
        compra.setUsdComprados(dto.getUsdComprados());
        compra.setCotizacionCompra(dto.getCotizacionCompra());
        JsonNullable<Long> inversionId = dto.getInversionId();
        if (inversionId != null && inversionId.isPresent() && inversionId.get() != null) {
            compra.setInversion(Inversion.builder().id(inversionId.get()).build());
        }
        return compra;
    }

    public CompraUsd convertRequest(CompraUsdRequestDto request) {
        if (request == null) {
            return null;
        }
        CompraUsd compra = new CompraUsd();
        compra.setFecha(request.getFecha());
        compra.setUsdComprados(request.getUsdComprados());
        compra.setCotizacionCompra(request.getCotizacionCompra());
        JsonNullable<Long> inversionId = request.getInversionId();
        if (inversionId != null && inversionId.isPresent() && inversionId.get() != null) {
            compra.setInversion(Inversion.builder().id(inversionId.get()).build());
        }
        return compra;
    }
}
