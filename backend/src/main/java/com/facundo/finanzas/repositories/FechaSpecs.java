package com.facundo.finanzas.repositories;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class FechaSpecs {

    private FechaSpecs() {}

    /** Filtra por el campo "fecha", ambos extremos inclusive. Cualquiera puede ser null. */
    public static <T> Specification<T> entre(LocalDate desde, LocalDate hasta) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("fecha"), desde));
            }
            if (hasta != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.get("fecha"), hasta));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }
}