package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.RecursoNoEncontradoException;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.CategoriaGasto;
import com.facundo.finanzas.models.Gasto;
import com.facundo.finanzas.repositories.CategoriaGastoRepository;
import com.facundo.finanzas.repositories.FechaSpecs;
import com.facundo.finanzas.repositories.GastoRepository;
import com.facundo.finanzas.services.GastoService;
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
public class GastoServiceImpl implements GastoService {

    private final GastoRepository repository;
    private final CategoriaGastoRepository categoriaRepository;

    @Override
    public List<Gasto> listar(LocalDate desde, LocalDate hasta, Long idCategoria) {
        validarRango(desde, hasta);
        Specification<Gasto> specification = FechaSpecs.entre(desde, hasta);
        if (idCategoria != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("categoria").get("id"), idCategoria));
        }
        return repository.findAll(specification, Sort.by("fecha", "id"));
    }

    @Override
    public Gasto obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El gasto " + id + " no existe"));
    }

    @Override
    @Transactional
    public Gasto crear(Gasto gasto) {
        CategoriaGasto categoria = validarYObtenerCategoria(gasto);
        validarCampos(gasto);
        gasto.setId(null);
        gasto.setConcepto(gasto.getConcepto().trim());
        gasto.setCategoria(categoria);
        return repository.save(gasto);
    }

    @Override
    @Transactional
    public Gasto actualizar(Long id, Gasto datos) {
        CategoriaGasto categoria = validarYObtenerCategoria(datos);
        validarCampos(datos);
        Gasto existente = obtener(id);
        existente.setFecha(datos.getFecha());
        existente.setCategoria(categoria);
        existente.setConcepto(datos.getConcepto().trim());
        existente.setMonto(datos.getMonto());
        return existente;
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private CategoriaGasto validarYObtenerCategoria(Gasto gasto) {
        if (gasto == null || gasto.getCategoria() == null || gasto.getCategoria().getId() == null) {
            throw new SolicitudInvalidaException("La categoría es obligatoria");
        }
        CategoriaGasto categoria = categoriaRepository.findById(gasto.getCategoria().getId())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría indicada no existe"));
        if (!Boolean.TRUE.equals(categoria.getActiva())) {
            throw new SolicitudInvalidaException("La categoría indicada está dada de baja");
        }
        return categoria;
    }

    private void validarCampos(Gasto gasto) {
        if (gasto.getFecha() == null) {
            throw new SolicitudInvalidaException("La fecha es obligatoria");
        }
        if (gasto.getConcepto() == null || gasto.getConcepto().isBlank()) {
            throw new SolicitudInvalidaException("El concepto es obligatorio");
        }
        if (gasto.getConcepto().trim().length() > 200) {
            throw new SolicitudInvalidaException("El concepto no puede superar los 200 caracteres");
        }
        if (gasto.getMonto() == null || gasto.getMonto().signum() <= 0) {
            throw new SolicitudInvalidaException("El monto debe ser mayor a 0");
        }
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("'desde' no puede ser posterior a 'hasta'");
        }
    }
}
