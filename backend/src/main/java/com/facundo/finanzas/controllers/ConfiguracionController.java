package com.facundo.finanzas.controllers;

import com.facundo.autogen.finanzas.api.ConfiguracionApi;
import com.facundo.autogen.finanzas.model.ConfiguracionDto;
import com.facundo.finanzas.converters.impl.ConfiguracionConverter;
import com.facundo.finanzas.models.Configuracion;
import com.facundo.finanzas.services.ConfiguracionService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class ConfiguracionController implements ConfiguracionApi {
    private ConfiguracionService configuracionService;
    private ConfiguracionConverter configuracionConverter;

    @Override
    public ResponseEntity<ConfiguracionDto> actualizarConfiguracion(ConfiguracionDto configuracionDto) {
        Configuracion configuracion = configuracionConverter.unconvert(configuracionDto);
        configuracionService.saveConfiguracion(configuracion);
        return ResponseEntity.ok(configuracionDto);
    }

    @Override
    public ResponseEntity<ConfiguracionDto> obtenerConfiguracion() {
        Configuracion configuracion = configuracionService.getConfiguracion();
        ConfiguracionDto configuracionDto = configuracionConverter.convert(configuracion);
        return ResponseEntity.ok(configuracionDto);
    }
}
