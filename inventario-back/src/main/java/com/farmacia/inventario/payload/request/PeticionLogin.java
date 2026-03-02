package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PeticionLogin {
    @NotBlank
    private String nombreUsuario;

    @NotBlank
    private String contrasena;
}
