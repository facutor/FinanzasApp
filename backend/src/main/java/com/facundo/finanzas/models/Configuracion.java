package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "Configuracion")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Configuracion {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "configuracion_seq")
    @SequenceGenerator(name = "configuracion_seq", sequenceName = "configuracion_seq", allocationSize = 1)
    private Long id;

    @Column
    private BigDecimal dolarReferencia;

    @Column
    private BigDecimal objetivoAhorroMensualUsd;

    @Column
    private LocalDate primerMesResumen;

    @Column
    private Integer mesesProyeccion;

}
