package com.facundo.finanzas.repositories;

import com.facundo.finanzas.models.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IngresoRepository extends JpaRepository<Ingreso, Long>, JpaSpecificationExecutor<Ingreso> {
    List<Ingreso> findByFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta);
}

