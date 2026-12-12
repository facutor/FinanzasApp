package com.facundo.finanzas.services;

import com.facundo.finanzas.models.Configuracion;

public interface ConfiguracionService {
    public Configuracion getConfiguracion();
    public Configuracion saveConfiguracion(Configuracion configuracion);
}
