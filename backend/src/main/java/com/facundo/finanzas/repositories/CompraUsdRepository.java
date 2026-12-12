package com.facundo.finanzas.repositories;

import com.facundo.finanzas.models.CompraUsd;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CompraUsdRepository  extends JpaRepository<CompraUsd, Long>, JpaSpecificationExecutor<CompraUsd> {
}
