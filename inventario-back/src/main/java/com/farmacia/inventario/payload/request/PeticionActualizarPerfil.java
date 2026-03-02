package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class PeticionActualizarPerfil {
    @Email
    private String correo;

    private String fotoPerfil;
}
