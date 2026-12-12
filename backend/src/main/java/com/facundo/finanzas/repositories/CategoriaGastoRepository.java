package com.facundo.finanzas.repositories;

import com.facundo.finanzas.models.CategoriaGasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaGastoRepository  extends JpaRepository<CategoriaGasto, Long>, JpaSpecificationExecutor<CategoriaGasto> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
