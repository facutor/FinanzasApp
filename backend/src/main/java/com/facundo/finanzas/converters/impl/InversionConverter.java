package com.facundo.finanzas.converters.impl;

import com.facundo.autogen.finanzas.model.InversionDto;
import com.facundo.autogen.finanzas.model.InversionRequestDto;
import com.facundo.autogen.finanzas.model.MonedaDto;
import com.facundo.autogen.finanzas.model.TipoInversionDto;
import com.facundo.finanzas.converters.ModelConverter;
import com.facundo.finanzas.models.Configuracion;
import com.facundo.finanzas.models.Inversion;
import com.facundo.finanzas.services.ConfiguracionService;
import lombok.RequiredArgsConstructor;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class InversionConverter extends ModelConverter<InversionDto, Inversion> {

    private static final BigDecimal DIAS_ANIO = BigDecimal.valueOf(365);

    private final ConfiguracionService configuracionService;

    @Override
    protected InversionDto convertToDest(Inversion model) {
        Configuracion configuracion = configuracionService.getConfiguracion();
        LocalDate hoy = LocalDate.now();
        boolean activa = model.getFechaRescate() == null || model.getFechaRescate().isAfter(hoy);
        LocalDate fechaCorte = activa ? hoy : model.getFechaRescate();
        long dias = Math.max(0, ChronoUnit.DAYS.between(model.getFechaInicio(), fechaCorte));
        if (model.getPlazoDias() != null) {
            dias = Math.min(dias, model.getPlazoDias());
        }

        BigDecimal ganancia = model.getCapitalInvertido().multiply(model.getTna())
                .multiply(BigDecimal.valueOf(dias)).divide(DIAS_ANIO, 2, RoundingMode.HALF_UP);
        BigDecimal valorActual = model.getCapitalInvertido().add(ganancia);
        BigDecimal gananciaAnual = model.getCapitalInvertido().multiply(model.getTna());
        BigDecimal dolar = configuracion.getDolarReferencia();
        boolean esUsd = "USD".equals(model.getMoneda());

        InversionDto dto = new InversionDto();
        dto.setId(model.getId());
        dto.setNombre(model.getNombre());
        dto.setTipo(TipoInversionDto.fromValue(model.getTipo()));
        dto.setMoneda(MonedaDto.fromValue(model.getMoneda()));
        dto.setCapitalInvertido(model.getCapitalInvertido());
        dto.setFechaInicio(model.getFechaInicio());
        dto.setTna(model.getTna());
        dto.setPlazoDias(model.getPlazoDias());
        dto.setFechaRescate(JsonNullable.of(model.getFechaRescate()));
        dto.setActiva(activa);
        dto.setDiasContados((int) dias);
        dto.setGananciaALaFecha(ganancia);
        dto.setValorActualEstimado(valorActual);
        dto.setGananciaProyectada1Anio(gananciaAnual);
        dto.setValorActualArs(esUsd ? valorActual.multiply(dolar) : valorActual);
        dto.setValorActualUsd(esUsd ? valorActual : valorActual.divide(dolar, 2, RoundingMode.HALF_UP));
        dto.setGananciaALaFechaArs(esUsd ? ganancia.multiply(dolar) : ganancia);
        return dto;
    }

    @Override
    protected Inversion convertFromDest(InversionDto dto) {
        Inversion inversion = new Inversion();
        inversion.setId(dto.getId());
        inversion.setNombre(dto.getNombre());
        inversion.setTipo(dto.getTipo() == null ? null : dto.getTipo().getValue());
        inversion.setMoneda(dto.getMoneda() == null ? null : dto.getMoneda().getValue());
        inversion.setCapitalInvertido(dto.getCapitalInvertido());
        inversion.setFechaInicio(dto.getFechaInicio());
        inversion.setTna(dto.getTna());
        inversion.setPlazoDias(dto.getPlazoDias());
        JsonNullable<LocalDate> fechaRescate = dto.getFechaRescate();
        if (fechaRescate != null && fechaRescate.isPresent()) {
            inversion.setFechaRescate(fechaRescate.get());
        }
        return inversion;
    }

    public Inversion convertRequest(InversionRequestDto request) {
        if (request == null) {
            return null;
        }
        Inversion inversion = new Inversion();
        inversion.setNombre(request.getNombre());
        inversion.setTipo(request.getTipo() == null ? null : request.getTipo().getValue());
        inversion.setMoneda(request.getMoneda() == null ? null : request.getMoneda().getValue());
        inversion.setCapitalInvertido(request.getCapitalInvertido());
        inversion.setFechaInicio(request.getFechaInicio());
        inversion.setTna(request.getTna());
        inversion.setPlazoDias(request.getPlazoDias());
        JsonNullable<LocalDate> fechaRescate = request.getFechaRescate();
        if (fechaRescate != null && fechaRescate.isPresent()) {
            inversion.setFechaRescate(fechaRescate.get());
        }
        return inversion;
    }
}
