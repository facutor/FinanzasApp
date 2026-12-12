package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.ConfiguracionDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.Configuracion;
import org.springframework.stereotype.Component;

@Component
public class ConfiguracionConverter extends ModelConverter<ConfiguracionDto, Configuracion> {
    @Override
    protected ConfiguracionDto convertToDest(Configuracion model) {
        ConfiguracionDto dto = new ConfiguracionDto();
        dto.setDolarReferencia(model.getDolarReferencia());
        dto.setMesesProyeccion(model.getMesesProyeccion());
        dto.setObjetivoAhorroMensualUsd(model.getObjetivoAhorroMensualUsd());
        dto.setPrimerMesResumen(model.getPrimerMesResumen());
        return dto;
    }

    @Override
    protected Configuracion convertFromDest(ConfiguracionDto model) {
        Configuracion configuracion = new Configuracion();
        configuracion.setDolarReferencia(model.getDolarReferencia());
        configuracion.setMesesProyeccion(model.getMesesProyeccion());
        configuracion.setObjetivoAhorroMensualUsd(model.getObjetivoAhorroMensualUsd());
        configuracion.setPrimerMesResumen(model.getPrimerMesResumen());
        return configuracion;
    }
}
