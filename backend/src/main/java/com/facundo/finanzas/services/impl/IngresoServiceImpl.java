package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.RecursoNoEncontradoException;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.Ingreso;
import com.facundo.finanzas.repositories.FechaSpecs;
import com.facundo.finanzas.repositories.IngresoRepository;
import com.facundo.finanzas.services.IngresoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngresoServiceImpl implements IngresoService {

    private final IngresoRepository repository;

    @Override
    public List<Ingreso> listar(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("'desde' no puede ser posterior a 'hasta'");
        }
        return repository.findAll(FechaSpecs.entre(desde, hasta), Sort.by("fecha", "id"));
    }

    @Override
    public Ingreso obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El ingreso " + id + " no existe"));
    }

    @Override
    @Transactional
    public Ingreso crear(Ingreso ingreso) {
        validar(ingreso);
        return repository.save(ingreso);
    }

    @Override
    @Transactional
    public Ingreso actualizar(Long id, Ingreso datos) {
        validar(datos);
        Ingreso existente = obtener(id);
        copiarCampos(datos, existente);
        return existente;                // Hibernate guarda el cambio al cerrar la transacción
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));  // si no existe, responde 404
    }

    private void copiarCampos(Ingreso origen, Ingreso destino) {
        destino.setFecha(origen.getFecha());
        destino.setConcepto(origen.getConcepto().trim());
        destino.setMonto(origen.getMonto());
    }

    private void validar(Ingreso i) {
        if (i.getFecha() == null) {
            throw new SolicitudInvalidaException("La fecha es obligatoria");
        }
        if (i.getConcepto() == null || i.getConcepto().isBlank()) {
            throw new SolicitudInvalidaException("El concepto es obligatorio");
        }
        if (i.getConcepto().trim().length() > 200) {
            throw new SolicitudInvalidaException("El concepto no puede superar los 200 caracteres");
        }
        if (i.getMonto() == null || i.getMonto().signum() <= 0) {
            throw new SolicitudInvalidaException("El monto debe ser mayor a 0");
        }
    }
}