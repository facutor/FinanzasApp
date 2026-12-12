package com.facundo.finanzas.services;

import com.facundo.autogen.finanzas.model.ProyeccionAhorroDto;
import com.facundo.autogen.finanzas.model.ResumenMensualDto;
import com.facundo.autogen.finanzas.model.ResumenPatrimonioDto;
import org.springframework.lang.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ResumenService {
    ResumenMensualDto obtenerResumenMensual(@Nullable LocalDate desde, Integer meses);
    ResumenPatrimonioDto obtenerResumenPatrimonio();
    ProyeccionAhorroDto obtenerProyeccionAhorro(@Nullable Integer meses, @Nullable BigDecimal aporteMensualUsd);
}
