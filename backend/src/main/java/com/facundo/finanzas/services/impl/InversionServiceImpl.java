package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.RecursoNoEncontradoException;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.Inversion;
import com.facundo.finanzas.repositories.InversionRepository;
import com.facundo.finanzas.services.InversionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InversionServiceImpl implements InversionService {

    private static final Set<String> TIPOS = Set.of(
            "FONDO_COMUN", "PLAZO_FIJO", "CUENTA_REMUNERADA", "BONO_CEDEAR", "CRIPTO", "EFECTIVO_OTROS");

    private final InversionRepository repository;

    @Override
    public List<Inversion> listar(String moneda, String tipo, Boolean activas) {
        Specification<Inversion> specification = (root, query, cb) -> cb.conjunction();
        if (moneda != null && !moneda.isBlank()) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("moneda"), moneda.trim().toUpperCase()));
        }
        if (tipo != null && !tipo.isBlank()) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("tipo"), tipo.trim().toUpperCase()));
        }
        if (Boolean.TRUE.equals(activas)) {
            LocalDate hoy = LocalDate.now();
            specification = specification.and((root, query, cb) -> cb.or(
                    cb.isNull(root.get("fechaRescate")), cb.greaterThan(root.get("fechaRescate"), hoy)));
        }
        return repository.findAll(specification, Sort.by(Sort.Order.desc("fechaInicio"), Sort.Order.asc("id")));
    }

    @Override
    public Inversion obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La inversión " + id + " no existe"));
    }

    @Override
    @Transactional
    public Inversion crear(Inversion inversion) {
        validar(inversion);
        inversion.setId(null);
        normalizar(inversion);
        return repository.save(inversion);
    }

    @Override
    @Transactional
    public Inversion actualizar(Long id, Inversion datos) {
        validar(datos);
        Inversion existente = obtener(id);
        existente.setNombre(datos.getNombre().trim());
        existente.setTipo(datos.getTipo().trim().toUpperCase());
        existente.setMoneda(datos.getMoneda().trim().toUpperCase());
        existente.setCapitalInvertido(datos.getCapitalInvertido());
        existente.setFechaInicio(datos.getFechaInicio());
        existente.setTna(datos.getTna());
        existente.setPlazoDias(datos.getPlazoDias());
        existente.setFechaRescate(datos.getFechaRescate());
        return existente;
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private void validar(Inversion inversion) {
        if (inversion == null || inversion.getNombre() == null || inversion.getNombre().isBlank()) {
            throw new SolicitudInvalidaException("El nombre de la inversión es obligatorio");
        }
        if (inversion.getNombre().trim().length() > 200) {
            throw new SolicitudInvalidaException("El nombre de la inversión no puede superar los 200 caracteres");
        }
        if (inversion.getTipo() == null || !TIPOS.contains(inversion.getTipo().trim().toUpperCase())) {
            throw new SolicitudInvalidaException("El tipo de inversión no es válido");
        }
        if (inversion.getMoneda() == null || !("ARS".equalsIgnoreCase(inversion.getMoneda().trim())
                || "USD".equalsIgnoreCase(inversion.getMoneda().trim()))) {
            throw new SolicitudInvalidaException("La moneda debe ser ARS o USD");
        }
        if (inversion.getCapitalInvertido() == null || inversion.getCapitalInvertido().signum() <= 0) {
            throw new SolicitudInvalidaException("El capital invertido debe ser mayor a 0");
        }
        if (inversion.getFechaInicio() == null) {
            throw new SolicitudInvalidaException("La fecha de inicio es obligatoria");
        }
        if (inversion.getTna() == null || inversion.getTna().compareTo(BigDecimal.ZERO) < 0) {
            throw new SolicitudInvalidaException("La TNA no puede ser negativa");
        }
        if (inversion.getPlazoDias() != null && inversion.getPlazoDias() <= 0) {
            throw new SolicitudInvalidaException("El plazo debe ser mayor a 0 días");
        }
        if (inversion.getFechaRescate() != null && inversion.getFechaRescate().isBefore(inversion.getFechaInicio())) {
            throw new SolicitudInvalidaException("La fecha de rescate no puede ser anterior a la fecha de inicio");
        }
    }

    private void normalizar(Inversion inversion) {
        inversion.setNombre(inversion.getNombre().trim());
        inversion.setTipo(inversion.getTipo().trim().toUpperCase());
        inversion.setMoneda(inversion.getMoneda().trim().toUpperCase());
    }
}
