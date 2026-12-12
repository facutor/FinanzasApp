package com.facundo.finanzas.services;

import com.facundo.finanzas.models.Gasto;
import com.facundo.finanzas.models.Ingreso;

import java.time.LocalDate;
import java.util.List;

public interface GastoService{
    List<Gasto> listar(LocalDate desde, LocalDate hasta, Long idCategoria);
    Gasto obtener(Long id);
    Gasto crear(Gasto gasto);
    Gasto actualizar(Long id, Gasto datos);
    void eliminar(Long id);
}
