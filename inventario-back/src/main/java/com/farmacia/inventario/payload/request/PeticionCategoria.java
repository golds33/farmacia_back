package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PeticionCategoria {
    @NotBlank
    private String nombre;

    private String descripcion;
}
