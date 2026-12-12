package com.facundo.finanzas.services.impl;

import com.facundo.autogen.finanzas.model.ProyeccionAhorroDto;
import com.facundo.autogen.finanzas.model.ResumenMensualDto;
import com.facundo.autogen.finanzas.model.ResumenMesDto;
import com.facundo.autogen.finanzas.model.ResumenPatrimonioDto;
import com.facundo.autogen.finanzas.model.ResumenTotalesDto;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.Configuracion;
import com.facundo.finanzas.models.CompraUsd;
import com.facundo.finanzas.models.Gasto;
import com.facundo.finanzas.models.Ingreso;
import com.facundo.finanzas.models.Inversion;
import com.facundo.finanzas.services.ComprasUSDService;
import com.facundo.finanzas.services.ConfiguracionService;
import com.facundo.finanzas.services.GastoService;
import com.facundo.finanzas.services.IngresoService;
import com.facundo.finanzas.services.InversionService;
import com.facundo.finanzas.services.ResumenService;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResumenServiceImpl implements ResumenService {

    private static final RoundingMode REDONDEO = RoundingMode.HALF_UP;
    private static final BigDecimal DIAS_ANIO = new BigDecimal("365");

    private final ConfiguracionService configuracionService;
    private final IngresoService ingresoService;
    private final GastoService gastoService;
    private final ComprasUSDService comprasUsdService;
    private final InversionService inversionService;

    @Override
    public ResumenMensualDto obtenerResumenMensual(@Nullable LocalDate desde, Integer meses) {
        Configuracion configuracion = configuracionService.getConfiguracion();
        LocalDate inicio = desde != null ? desde : configuracion.getPrimerMesResumen();
        if (inicio == null) {
            throw new SolicitudInvalidaException("El primer mes del resumen no está configurado");
        }
        if (inicio.getDayOfMonth() != 1) {
            throw new SolicitudInvalidaException("La fecha 'desde' debe ser el primer día del mes");
        }
        if (meses == null || meses < 1 || meses > 60) {
            throw new SolicitudInvalidaException("La cantidad de meses debe estar entre 1 y 60");
        }

        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalGastos = BigDecimal.ZERO;
        BigDecimal totalUsd = BigDecimal.ZERO;
        BigDecimal totalCostoUsd = BigDecimal.ZERO;
        ResumenMensualDto respuesta = new ResumenMensualDto();

        for (int i = 0; i < meses; i++) {
            LocalDate mes = inicio.plusMonths(i).withDayOfMonth(1);
            LocalDate fin = mes.plusMonths(1).minusDays(1);

            BigDecimal ingresos = sumarIngresos(ingresoService.listar(mes, fin));
            BigDecimal gastos = sumarGastos(gastoService.listar(mes, fin, null));
            List<CompraUsd> compras = comprasUsdService.listar(mes, fin, null);
            BigDecimal usd = compras.stream()
                    .map(CompraUsd::getUsdComprados)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal costoUsd = compras.stream()
                    .map(compra -> compra.getUsdComprados().multiply(compra.getCotizacionCompra()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal cotizacionPromedio = dividirSiNoEsCero(costoUsd, usd);
            BigDecimal saldoLibre = ingresos.subtract(gastos).subtract(costoUsd);
            BigDecimal porcentajeAhorro = dividirSiNoEsCero(costoUsd, ingresos);
            BigDecimal cumplimiento = dividirSiNoEsCero(usd, configuracion.getObjetivoAhorroMensualUsd());
            BigDecimal faltan = configuracion.getObjetivoAhorroMensualUsd().subtract(usd).max(BigDecimal.ZERO);

            respuesta.addMesesItem(new ResumenMesDto()
                    .mes(mes)
                    .ingresosArs(ingresos)
                    .gastosArs(gastos)
                    .usdComprados(usd)
                    .costoUsdArs(costoUsd)
                    .cotizacionPromedio(cotizacionPromedio)
                    .saldoLibreArs(saldoLibre)
                    .porcentajeIngresoAAhorroUsd(porcentajeAhorro)
                    .cumplimientoObjetivo(cumplimiento)
                    .faltanParaObjetivoUsd(faltan));

            totalIngresos = totalIngresos.add(ingresos);
            totalGastos = totalGastos.add(gastos);
            totalUsd = totalUsd.add(usd);
            totalCostoUsd = totalCostoUsd.add(costoUsd);
        }

        ResumenTotalesDto totales = new ResumenTotalesDto()
                .ingresosArs(totalIngresos)
                .gastosArs(totalGastos)
                .usdComprados(totalUsd)
                .costoUsdArs(totalCostoUsd)
                .cotizacionPromedio(dividirSiNoEsCero(totalCostoUsd, totalUsd))
                .saldoLibreArs(totalIngresos.subtract(totalGastos).subtract(totalCostoUsd))
                .porcentajeIngresoAAhorroUsd(dividirSiNoEsCero(totalCostoUsd, totalIngresos));
        return respuesta.totales(totales);
    }

    @Override
    public ResumenPatrimonioDto obtenerResumenPatrimonio() {
        Configuracion configuracion = configuracionService.getConfiguracion();
        LocalDate hoy = LocalDate.now();
        List<Inversion> inversiones = inversionService.listar(null, null, null);

        BigDecimal totalArs = BigDecimal.ZERO;
        BigDecimal gananciaAlDia = BigDecimal.ZERO;
        BigDecimal gananciaAnual = BigDecimal.ZERO;
        BigDecimal gananciaRealizada = BigDecimal.ZERO;
        int activas = 0;

        for (Inversion inversion : inversiones) {
            boolean activa = inversion.getFechaRescate() == null || inversion.getFechaRescate().isAfter(hoy);
            BigDecimal baseArs = valorArs(inversion, configuracion.getDolarReferencia());

            if (activa) {
                activas++;
                totalArs = totalArs.add(baseArs);
                BigDecimal tna = inversion.getTna();
                gananciaAnual = gananciaAnual.add(baseArs.multiply(tna));
                long dias = Math.max(0, ChronoUnit.DAYS.between(inversion.getFechaInicio(), hoy));
                gananciaAlDia = gananciaAlDia.add(baseArs.multiply(tna)
                        .multiply(new BigDecimal(dias)).divide(DIAS_ANIO, 12, REDONDEO));
            } else {
                LocalDate desde = inversion.getFechaInicio();
                LocalDate hasta = inversion.getFechaRescate();
                long dias = Math.max(0, ChronoUnit.DAYS.between(desde, hasta));
                gananciaRealizada = gananciaRealizada.add(baseArs.multiply(inversion.getTna())
                        .multiply(new BigDecimal(dias)).divide(DIAS_ANIO, 12, REDONDEO));
            }
        }

        BigDecimal totalUsd = dividirSiNoEsCero(totalArs, configuracion.getDolarReferencia());
        BigDecimal rendimientoPonderado = dividirSiNoEsCero(gananciaAnual, totalArs);
        BigDecimal costoObjetivo = configuracion.getObjetivoAhorroMensualUsd()
                .multiply(configuracion.getDolarReferencia());

        LocalDate primerMes = configuracion.getPrimerMesResumen();
        BigDecimal ingresosPrimerMes = BigDecimal.ZERO;
        if (primerMes != null) {
            LocalDate fin = primerMes.plusMonths(1).minusDays(1);
            ingresosPrimerMes = sumarIngresos(ingresoService.listar(primerMes, fin));
        }

        return new ResumenPatrimonioDto()
                .totalInversionesArs(totalArs)
                .totalInversionesUsd(totalUsd)
                .gananciaALaFechaArs(gananciaAlDia)
                .gananciaProyectada1AnioArs(gananciaAnual)
                .rendimientoAnualPonderado(rendimientoPonderado)
                .costoObjetivoMensualArs(costoObjetivo)
                .porcentajeIngresoPrimerMes(dividirSiNoEsCero(costoObjetivo, ingresosPrimerMes))
                .gananciaRealizadaArs(gananciaRealizada)
                .cantidadInversionesActivas(activas);
    }

    @Override
    public ProyeccionAhorroDto obtenerProyeccionAhorro(@Nullable Integer meses,
                                                       @Nullable BigDecimal aporteMensualUsd) {
        Configuracion configuracion = configuracionService.getConfiguracion();
        int cantidadMeses = meses != null ? meses : configuracion.getMesesProyeccion();
        BigDecimal aporte = aporteMensualUsd != null
                ? aporteMensualUsd
                : configuracion.getObjetivoAhorroMensualUsd();
        if (cantidadMeses < 1 || cantidadMeses > 600) {
            throw new SolicitudInvalidaException("La cantidad de meses debe estar entre 1 y 600");
        }
        if (aporte.signum() < 0) {
            throw new SolicitudInvalidaException("El aporte mensual no puede ser negativo");
        }

        ResumenPatrimonioDto patrimonio = obtenerResumenPatrimonio();
        BigDecimal ahorroActualUsd = patrimonio.getTotalInversionesUsd() != null
                ? patrimonio.getTotalInversionesUsd()
                : BigDecimal.ZERO;
        BigDecimal rendimientoAnual = patrimonio.getRendimientoAnualPonderado() != null
                ? patrimonio.getRendimientoAnualPonderado()
                : BigDecimal.ZERO;
        BigDecimal rendimientoMensual = rendimientoAnual.divide(new BigDecimal("12"), 12, REDONDEO);
        BigDecimal factorMensual = BigDecimal.ONE.add(rendimientoMensual);

        BigDecimal ahorroActualFuturo = ahorroActualUsd.multiply(factorMensual.pow(cantidadMeses));
        BigDecimal aportesAcumulados;
        if (rendimientoMensual.signum() == 0) {
            aportesAcumulados = aporte.multiply(new BigDecimal(cantidadMeses));
        } else {
            BigDecimal factorAportes = factorMensual.pow(cantidadMeses).subtract(BigDecimal.ONE)
                    .divide(rendimientoMensual, 12, REDONDEO);
            aportesAcumulados = aporte.multiply(factorAportes);
        }

        BigDecimal ahorroTotalUsd = ahorroActualFuturo.add(aportesAcumulados);
        BigDecimal ahorroTotalArs = ahorroTotalUsd.multiply(configuracion.getDolarReferencia());
        BigDecimal aportesSinRendimiento = aporte.multiply(new BigDecimal(cantidadMeses));
        BigDecimal gananciaProyectada = ahorroTotalUsd.subtract(ahorroActualUsd).subtract(aportesSinRendimiento);

        return new ProyeccionAhorroDto()
                .meses(cantidadMeses)
                .aporteMensualUsd(aporte)
                .rendimientoMensual(rendimientoMensual)
                .ahorroActualUsd(ahorroActualUsd)
                .ahorroActualHaciaElFuturoUsd(ahorroActualFuturo)
                .aportesAcumuladosUsd(aportesAcumulados)
                .ahorroTotalProyectadoUsd(ahorroTotalUsd)
                .ahorroTotalProyectadoArs(ahorroTotalArs)
                .gananciaProyectadaUsd(gananciaProyectada);
    }

    private BigDecimal sumarIngresos(List<Ingreso> ingresos) {
        return ingresos.stream().map(Ingreso::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarGastos(List<Gasto> gastos) {
        return gastos.stream().map(Gasto::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal valorArs(Inversion inversion, BigDecimal dolarReferencia) {
        if ("USD".equalsIgnoreCase(inversion.getMoneda())) {
            return inversion.getCapitalInvertido().multiply(dolarReferencia);
        }
        return inversion.getCapitalInvertido();
    }

    private BigDecimal dividirSiNoEsCero(BigDecimal numerador, BigDecimal denominador) {
        if (denominador == null || numerador == null || denominador.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return numerador.divide(denominador, 12, REDONDEO);
    }
}
