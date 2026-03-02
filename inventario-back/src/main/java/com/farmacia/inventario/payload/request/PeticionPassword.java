package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PeticionPassword {
    @NotBlank
    private String contrasenaActual;

    @NotBlank
    private String nuevaContrasena;
}
