package com.facundo.finanzas.repositories;

import com.facundo.finanzas.models.Inversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InversionRepository extends JpaRepository<Inversion, Long>, JpaSpecificationExecutor<Inversion> {
}

