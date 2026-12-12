package com.facundo.finanzas.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "CategoriaGasto")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaGasto {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "categoria_gasto_seq")
    @SequenceGenerator(name = "categoria_gasto_seq", sequenceName = "categoria_gasto_seq", allocationSize = 1)
    private Long id;

    @Column
    private String nombre;

    @Column
    private Boolean activa;

}
