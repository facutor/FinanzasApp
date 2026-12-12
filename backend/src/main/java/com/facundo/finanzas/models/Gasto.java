package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "Gasto")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Gasto{
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "gasto_seq")
    @SequenceGenerator(name = "gasto_seq", sequenceName = "gasto_seq", allocationSize = 1)
    private Long id;

    @Column
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", referencedColumnName = "id")
    private CategoriaGasto categoria;

    @Column
    private String concepto;

    @Column
    private BigDecimal monto;
}
