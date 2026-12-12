package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.Configuracion;
import com.facundo.finanzas.repositories.ConfiguracionRepository;
import com.facundo.finanzas.services.ConfiguracionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConfiguracionServiceImpl implements ConfiguracionService {

    private static final Long ID_UNICO = 1L;

    private final ConfiguracionRepository repository;

    @Override
    public Configuracion getConfiguracion() {
        return repository.findById(ID_UNICO)
                .orElseThrow(() -> new IllegalStateException( "Falta la fila de configuración (id = 1). Revisá la migración V1."));
    }

    @Override
    @Transactional
    public Configuracion saveConfiguracion(Configuracion nueva) {
        validar(nueva);
        Configuracion actual = getConfiguracion();
        // Se copian los campos uno a uno: el id de 'nueva' se ignora a propósito
        actual.setDolarReferencia(nueva.getDolarReferencia());
        actual.setObjetivoAhorroMensualUsd(nueva.getObjetivoAhorroMensualUsd());
        actual.setPrimerMesResumen(nueva.getPrimerMesResumen());
        actual.setMesesProyeccion(nueva.getMesesProyeccion());
        return actual; // Hibernate guarda los cambios al cerrar la transacción
    }

    private void validar(Configuracion c) {
        if (c.getDolarReferencia() == null || c.getDolarReferencia().signum() <= 0) {
            throw new SolicitudInvalidaException("El dólar de referencia debe ser mayor a 0");
        }
        if (c.getObjetivoAhorroMensualUsd() == null || c.getObjetivoAhorroMensualUsd().signum() < 0) {
            throw new SolicitudInvalidaException("El objetivo de ahorro mensual no puede ser negativo");
        }
        if (c.getPrimerMesResumen() != null && c.getPrimerMesResumen().getDayOfMonth() != 1) {
            throw new SolicitudInvalidaException("El primer mes del resumen debe ser el día 1 del mes");
        }
        if (c.getMesesProyeccion() == null || c.getMesesProyeccion() < 1) {
            throw new SolicitudInvalidaException("Los meses de proyección deben ser al menos 1");
        }
    }
}
