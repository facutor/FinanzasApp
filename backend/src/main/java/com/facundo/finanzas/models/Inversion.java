package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "Inversion")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inversion {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "inversion_seq")
    @SequenceGenerator(name = "inversion_seq", sequenceName = "inversion_seq", allocationSize = 1)
    private Long id;

    @Column
    private String nombre;

    @Column
    private String tipo;

    @Column
    private String moneda;

    @Column
    private BigDecimal capitalInvertido;

    @Column
    private LocalDate fechaInicio;

    @Column
    private BigDecimal tna;

    @Column
    private Integer plazoDias;

    @Column
    private LocalDate fechaRescate;
}
