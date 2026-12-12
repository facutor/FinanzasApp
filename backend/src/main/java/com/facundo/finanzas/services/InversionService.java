package com.facundo.finanzas.services;

import com.facundo.finanzas.models.Inversion;

import java.util.List;

public interface InversionService {
    List<Inversion> listar(String moneda, String tipo, Boolean activas);
    Inversion obtener(Long id);
    Inversion crear(Inversion inversion);
    Inversion actualizar(Long id, Inversion datos);
    void eliminar(Long id);
}
