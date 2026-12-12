package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.GastoDto;
import com.facundo.autogen.finanzas.model.GastoRequestDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.CategoriaGasto;
import com.facundo.finanzas.models.Gasto;
import org.springframework.stereotype.Component;

@Component
public class GastoConverter extends ModelConverter<GastoDto, Gasto> {

    @Override
    protected GastoDto convertToDest(Gasto model) {
        GastoDto dto = new GastoDto();
        dto.setId(model.getId());
        dto.setFecha(model.getFecha());
        dto.setConcepto(model.getConcepto());
        dto.setMonto(model.getMonto());
        if (model.getCategoria() != null) {
            dto.setCategoriaId(model.getCategoria().getId());
            dto.setCategoriaNombre(model.getCategoria().getNombre());
        }
        return dto;
    }

    @Override
    protected Gasto convertFromDest(GastoDto dto) {
        Gasto gasto = new Gasto();
        gasto.setId(dto.getId());
        gasto.setFecha(dto.getFecha());
        gasto.setConcepto(dto.getConcepto());
        gasto.setMonto(dto.getMonto());
        setCategoria(dto.getCategoriaId(), gasto);
        return gasto;
    }

    public Gasto convertRequest(GastoRequestDto request) {
        if (request == null) {
            return null;
        }
        Gasto gasto = new Gasto();
        gasto.setFecha(request.getFecha());
        gasto.setConcepto(request.getConcepto());
        gasto.setMonto(request.getMonto());
        setCategoria(request.getCategoriaId(), gasto);
        return gasto;
    }

    private void setCategoria(Long categoriaId, Gasto gasto) {
        if (categoriaId != null) {
            gasto.setCategoria(CategoriaGasto.builder().id(categoriaId).build());
        }
    }
}
