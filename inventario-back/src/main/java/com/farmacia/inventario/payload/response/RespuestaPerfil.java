package com.farmacia.inventario.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespuestaPerfil {
    private String token;
    private String tipo = "Bearer";
    private Long id;
    private String nombreUsuario;
    private String correo;
    private List<String> roles;
    private String fotoPerfil;

    public RespuestaPerfil(String token, Long id, String nombreUsuario, String correo, List<String> roles,
            String fotoPerfil) {
        this.token = token;
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.roles = roles;
        this.fotoPerfil = fotoPerfil;
    }
}
