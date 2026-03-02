package com.farmacia.inventario.controller;

import com.farmacia.inventario.model.Usuario;
import com.farmacia.inventario.payload.request.PeticionPassword;
import com.farmacia.inventario.payload.response.RespuestaMensaje;
import com.farmacia.inventario.payload.response.RespuestaUsuarioAdmin;
import com.farmacia.inventario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/usuarios")
// Proteger todas las rutas para que SOLO un ROL_ADMIN pueda acceder
@PreAuthorize("hasAuthority('ROL_ADMIN')")
public class ControladorUsuarioAdmin {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    PasswordEncoder codificador;

    @GetMapping
    public ResponseEntity<List<RespuestaUsuarioAdmin>> listarUsuarios() {
        List<RespuestaUsuarioAdmin> usuarios = usuarioRepository.findAll().stream().map(u -> {
            List<String> rolesStr = u.getRoles().stream()
                    .map(r -> r.getNombre().name())
                    .collect(Collectors.toList());
            return new RespuestaUsuarioAdmin(
                    u.getId(),
                    u.getNombreUsuario(),
                    u.getCorreo(),
                    rolesStr,
                    u.getFotoPerfil());
        }).collect(Collectors.toList());

        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> forzarCambioPassword(@PathVariable Long id, @RequestBody PeticionPassword peticion) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado"));

        usuario.setContrasena(codificador.encode(peticion.getNuevaContrasena()));
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(new RespuestaMensaje("Contraseña del usuario " + usuario.getNombreUsuario()
                + " actualizada forzosamente por el Administrador."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: Usuario no encontrado."));
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.ok(new RespuestaMensaje("El usuario ha sido eliminado correctamente del sistema."));
    }
}
