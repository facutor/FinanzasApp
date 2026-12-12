package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "Ingreso")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ingreso {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "ingreso_seq")
    @SequenceGenerator(name = "ingreso_seq", sequenceName = "ingreso_seq", allocationSize = 1)
    private Long id;

    @Column
    private LocalDate fecha;

    @Column
    private String concepto;

    @Column
    private BigDecimal monto;

}
