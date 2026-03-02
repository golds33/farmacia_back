package com.farmacia.inventario.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.Set;

@Data
public class PeticionRegistro {
    @NotBlank
    @Size(min = 3, max = 20)
    private String nombreUsuario;

    @NotBlank
    @Size(max = 50)
    @Email
    private String correo;

    private Set<String> roles;

    @NotBlank
    @Size(min = 6, max = 40)
    private String contrasena;
}
