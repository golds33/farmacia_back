package com.farmacia.inventario.payload.response;

import lombok.Data;
import java.util.List;

@Data
public class RespuestaJwt {
    private String token;
    private String tipo = "Bearer";
    private Long id;
    private String nombreUsuario;
    private String correo;
    private List<String> roles;

    public RespuestaJwt(String accessToken, Long id, String nombreUsuario, String correo, List<String> roles) {
        this.token = accessToken;
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.roles = roles;
    }
}
