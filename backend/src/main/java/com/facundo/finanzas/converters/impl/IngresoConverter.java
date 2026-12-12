package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.IngresoDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.Ingreso;
import org.springframework.stereotype.Component;

@Component
public class IngresoConverter extends ModelConverter<IngresoDto, Ingreso> {

    @Override
    protected IngresoDto convertToDest(Ingreso model) {
        IngresoDto dto = new IngresoDto();
        dto.setId(model.getId());
        dto.setConcepto(model.getConcepto());
        dto.setMonto(model.getMonto());
        dto.setFecha(model.getFecha());
        return dto;
    }

    @Override
    protected Ingreso convertFromDest(IngresoDto model) {
        Ingreso ingreso = new Ingreso();
        ingreso.setId(model.getId());
        ingreso.setConcepto(model.getConcepto());
        ingreso.setMonto(model.getMonto());
        ingreso.setFecha(model.getFecha());
        return ingreso;
    }
}
