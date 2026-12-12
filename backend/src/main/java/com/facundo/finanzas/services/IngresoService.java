package com.facundo.finanzas.services;

import com.facundo.finanzas.models.Ingreso;

import java.time.LocalDate;
import java.util.List;

public interface IngresoService {
    List<Ingreso> listar(LocalDate desde, LocalDate hasta);
    Ingreso obtener(Long id);
    Ingreso crear(Ingreso ingreso);
    Ingreso actualizar(Long id, Ingreso datos);
    void eliminar(Long id);
}
