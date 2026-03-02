package com.farmacia.inventario.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespuestaUsuarioAdmin {
    private Long id;
    private String nombreUsuario;
    private String correo;
    private List<String> roles;
    private String fotoPerfil;
}
