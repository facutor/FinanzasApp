package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.CategoriaGastoDto;
import com.facundo.autogen.finanzas.model.CategoriaGastoRequestDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.CategoriaGasto;
import org.springframework.stereotype.Component;

@Component
public class CategoriaGastoConverter extends ModelConverter<CategoriaGastoDto, CategoriaGasto> {

    @Override
    protected CategoriaGastoDto convertToDest(CategoriaGasto model) {
        return new CategoriaGastoDto(model.getNombre(), model.getActiva(), model.getId());
    }

    @Override
    protected CategoriaGasto convertFromDest(CategoriaGastoDto dto) {
        return CategoriaGasto.builder()
                .id(dto.getId())
                .nombre(dto.getNombre())
                .activa(dto.getActiva())
                .build();
    }

    public CategoriaGasto convertRequest(CategoriaGastoRequestDto request) {
        if (request == null) {
            return null;
        }
        return CategoriaGasto.builder()
                .nombre(request.getNombre())
                .activa(request.getActiva())
                .build();
    }
}
