package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table(name = "CompraUsd")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraUsd{
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "compra_usd_seq")
    @SequenceGenerator(name = "compra_usd_seq", sequenceName = "compra_usd_seq", allocationSize = 1)
    private Long id;


    @Column
    private LocalDate fecha;

    @Column
    private BigDecimal usdComprados;

    @Column
    private BigDecimal cotizacionCompra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inversion_id", referencedColumnName = "id")
    private Inversion inversion;

}
