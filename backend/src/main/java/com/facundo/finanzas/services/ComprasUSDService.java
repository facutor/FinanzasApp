package com.facundo.finanzas.services;

import com.facundo.finanzas.models.CompraUsd;

import java.time.LocalDate;
import java.util.List;

public interface ComprasUSDService {
    List<CompraUsd> listar(LocalDate desde, LocalDate hasta, Long idInversion);
    CompraUsd obtener(Long id);
    CompraUsd crear(CompraUsd compraUsd);
    CompraUsd actualizar(Long id, CompraUsd datos);
    void eliminar(Long id);
}
