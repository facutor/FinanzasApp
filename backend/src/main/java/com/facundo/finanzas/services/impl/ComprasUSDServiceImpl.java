package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.RecursoNoEncontradoException;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.CompraUsd;
import com.facundo.finanzas.models.Inversion;
import com.facundo.finanzas.repositories.CompraUsdRepository;
import com.facundo.finanzas.repositories.FechaSpecs;
import com.facundo.finanzas.repositories.InversionRepository;
import com.facundo.finanzas.services.ComprasUSDService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComprasUSDServiceImpl implements ComprasUSDService {

    private final CompraUsdRepository repository;
    private final InversionRepository inversionRepository;

    @Override
    public List<CompraUsd> listar(LocalDate desde, LocalDate hasta, Long idInversion) {
        validarRango(desde, hasta);
        Specification<CompraUsd> specification = FechaSpecs.entre(desde, hasta);
        if (idInversion != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("inversion").get("id"), idInversion));
        }
        return repository.findAll(specification, Sort.by("fecha", "id"));
    }

    @Override
    public CompraUsd obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La compra de dólares " + id + " no existe"));
    }

    @Override
    @Transactional
    public CompraUsd crear(CompraUsd compraUsd) {
        Inversion inversion = validarYObtenerInversion(compraUsd);
        validarCampos(compraUsd);
        compraUsd.setId(null);
        compraUsd.setInversion(inversion);
        return repository.save(compraUsd);
    }

    @Override
    @Transactional
    public CompraUsd actualizar(Long id, CompraUsd datos) {
        Inversion inversion = validarYObtenerInversion(datos);
        validarCampos(datos);
        CompraUsd existente = obtener(id);
        existente.setFecha(datos.getFecha());
        existente.setUsdComprados(datos.getUsdComprados());
        existente.setCotizacionCompra(datos.getCotizacionCompra());
        existente.setInversion(inversion);
        return existente;
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private Inversion validarYObtenerInversion(CompraUsd compra) {
        if (compra == null || compra.getInversion() == null) {
            return null;
        }
        Long inversionId = compra.getInversion().getId();
        if (inversionId == null) {
            throw new SolicitudInvalidaException("La inversión indicada no existe");
        }
        Inversion inversion = inversionRepository.findById(inversionId)
                .orElseThrow(() -> new SolicitudInvalidaException("La inversión indicada no existe"));
        if (!"USD".equals(inversion.getMoneda())) {
            throw new SolicitudInvalidaException("La inversión asociada debe estar denominada en USD");
        }
        return inversion;
    }

    private void validarCampos(CompraUsd compra) {
        if (compra == null || compra.getFecha() == null) {
            throw new SolicitudInvalidaException("La fecha es obligatoria");
        }
        if (compra.getUsdComprados() == null || compra.getUsdComprados().signum() <= 0) {
            throw new SolicitudInvalidaException("Los dólares comprados deben ser mayores a 0");
        }
        if (compra.getCotizacionCompra() == null || compra.getCotizacionCompra().signum() <= 0) {
            throw new SolicitudInvalidaException("La cotización de compra debe ser mayor a 0");
        }
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("'desde' no puede ser posterior a 'hasta'");
        }
    }
}
