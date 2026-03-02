package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PeticionProducto {
    @NotBlank
    private String nombre;

    private String descripcion;

    @NotNull
    private BigDecimal precio;

    @NotNull
    private Long categoriaId;

    @Min(0)
    private Integer stockInicial = 0;
}
