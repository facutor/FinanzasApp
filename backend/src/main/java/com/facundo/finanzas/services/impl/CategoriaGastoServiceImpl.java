package com.facundo.finanzas.services.impl;

import com.facundo.finanzas.exceptions.ConflictoException;
import com.facundo.finanzas.exceptions.RecursoNoEncontradoException;
import com.facundo.finanzas.exceptions.SolicitudInvalidaException;
import com.facundo.finanzas.models.CategoriaGasto;
import com.facundo.finanzas.repositories.CategoriaGastoRepository;
import com.facundo.finanzas.repositories.GastoRepository;
import com.facundo.finanzas.services.CategoriaGastoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaGastoServiceImpl implements CategoriaGastoService {

    private final CategoriaGastoRepository repository;
    private final GastoRepository gastoRepository;

    @Override
    public List<CategoriaGasto> listar(Boolean activas) {
        if (Boolean.TRUE.equals(activas)) {
            return repository.findAll((root, query, cb) -> cb.isTrue(root.get("activa")), Sort.by("nombre", "id"));
        }
        return repository.findAll(Sort.by("nombre", "id"));
    }

    @Override
    public CategoriaGasto obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría " + id + " no existe"));
    }

    @Override
    @Transactional
    public CategoriaGasto crear(CategoriaGasto categoriaGasto) {
        validar(categoriaGasto);
        categoriaGasto.setId(null);
        categoriaGasto.setNombre(categoriaGasto.getNombre().trim());
        if (categoriaGasto.getActiva() == null) {
            categoriaGasto.setActiva(true);
        }
        validarNombreUnico(categoriaGasto.getNombre(), null);
        return repository.save(categoriaGasto);
    }

    @Override
    @Transactional
    public CategoriaGasto actualizar(Long id, CategoriaGasto datos) {
        validar(datos);
        CategoriaGasto existente = obtener(id);
        String nombre = datos.getNombre().trim();
        validarNombreUnico(nombre, id);
        existente.setNombre(nombre);
        existente.setActiva(datos.getActiva() == null || datos.getActiva());
        return existente;
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        CategoriaGasto categoria = obtener(id);
        if (gastoRepository.existsByCategoria_Id(id)) {
            categoria.setActiva(false);
        } else {
            repository.delete(categoria);
        }
    }

    private void validar(CategoriaGasto categoria) {
        if (categoria == null || categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            throw new SolicitudInvalidaException("El nombre de la categoría es obligatorio");
        }
        if (categoria.getNombre().trim().length() > 100) {
            throw new SolicitudInvalidaException("El nombre de la categoría no puede superar los 100 caracteres");
        }
    }

    private void validarNombreUnico(String nombre, Long id) {
        boolean duplicado = id == null
                ? repository.existsByNombreIgnoreCase(nombre)
                : repository.existsByNombreIgnoreCaseAndIdNot(nombre, id);
        if (duplicado) {
            throw new ConflictoException("Ya existe una categoría con ese nombre");
        }
    }
}
