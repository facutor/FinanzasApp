package com.facundo.finanzas.services;

import com.facundo.finanzas.models.CategoriaGasto;

import java.util.List;

public interface CategoriaGastoService {
    List<CategoriaGasto> listar(Boolean activas);
    CategoriaGasto obtener(Long id);
    CategoriaGasto crear(CategoriaGasto categoriaGasto);
    CategoriaGasto actualizar(Long id, CategoriaGasto datos);
    void eliminar(Long id);
}
