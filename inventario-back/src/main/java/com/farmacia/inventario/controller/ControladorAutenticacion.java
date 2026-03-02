package com.farmacia.inventario.controller;

import com.farmacia.inventario.model.ERol;
import com.farmacia.inventario.model.Rol;
import com.farmacia.inventario.model.Usuario;
import com.farmacia.inventario.payload.request.PeticionLogin;
import com.farmacia.inventario.payload.request.PeticionRegistro;
import com.farmacia.inventario.payload.response.RespuestaJwt;
import com.farmacia.inventario.payload.response.RespuestaMensaje;
import com.farmacia.inventario.repository.RolRepository;
import com.farmacia.inventario.repository.UsuarioRepository;
import com.farmacia.inventario.security.jwt.UtilidadesJwt;
import com.farmacia.inventario.security.services.DetallesUsuarioImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class ControladorAutenticacion {
    @Autowired
    AuthenticationManager gestorAutenticacion;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    RolRepository rolRepository;

    @Autowired
    PasswordEncoder codificador;

    @Autowired
    UtilidadesJwt utilidadesJwt;

    @PostMapping("/login")
    public ResponseEntity<?> autenticarUsuario(@Valid @RequestBody PeticionLogin peticionLogin) {

        Authentication autenticacion = gestorAutenticacion.authenticate(
                new UsernamePasswordAuthenticationToken(peticionLogin.getNombreUsuario(),
                        peticionLogin.getContrasena()));

        SecurityContextHolder.getContext().setAuthentication(autenticacion);
        String jwt = utilidadesJwt.generarTokenJwt(autenticacion);

        DetallesUsuarioImpl detallesUsuario = (DetallesUsuarioImpl) autenticacion.getPrincipal();
        List<String> roles = detallesUsuario.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new RespuestaJwt(jwt,
                detallesUsuario.getId(),
                detallesUsuario.getUsername(),
                detallesUsuario.getCorreo(),
                roles));
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrarUsuario(@Valid @RequestBody PeticionRegistro peticionRegistro) {
        if (usuarioRepository.existsByNombreUsuario(peticionRegistro.getNombreUsuario())) {
            return ResponseEntity
                    .badRequest()
                    .body(new RespuestaMensaje("Error: ¡El nombre de usuario ya está en uso!"));
        }

        if (usuarioRepository.existsByCorreo(peticionRegistro.getCorreo())) {
            return ResponseEntity
                    .badRequest()
                    .body(new RespuestaMensaje("Error: ¡El correo ya está en uso!"));
        }

        Usuario usuario = new Usuario(peticionRegistro.getNombreUsuario(),
                peticionRegistro.getCorreo(),
                codificador.encode(peticionRegistro.getContrasena()));

        Set<String> strRoles = peticionRegistro.getRoles();
        Set<Rol> roles = new HashSet<>();

        if (strRoles == null) {
            Rol rolUsuario = rolRepository.findByNombre(ERol.ROL_USUARIO)
                    .orElseThrow(() -> new RuntimeException("Error: Rol no encontrado."));
            roles.add(rolUsuario);
        } else {
            strRoles.forEach(rol -> {
                switch (rol) {
                    case "admin":
                        Rol rolAdmin = rolRepository.findByNombre(ERol.ROL_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Rol no encontrado."));
                        roles.add(rolAdmin);
                        break;
                    case "gerente":
                        Rol rolGerente = rolRepository.findByNombre(ERol.ROL_GERENTE)
                                .orElseThrow(() -> new RuntimeException("Error: Rol no encontrado."));
                        roles.add(rolGerente);
                        break;
                    default:
                        Rol rolUsuario = rolRepository.findByNombre(ERol.ROL_USUARIO)
                                .orElseThrow(() -> new RuntimeException("Error: Rol no encontrado."));
                        roles.add(rolUsuario);
                }
            });
        }

        usuario.setRoles(roles);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(new RespuestaMensaje("¡Usuario registrado con éxito!"));
    }

    @PutMapping("/perfil/actualizar")
    public ResponseEntity<?> actualizarPerfil(
            @RequestBody com.farmacia.inventario.payload.request.PeticionActualizarPerfil peticion) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        String nombreUsuario = autenticacion.getName();

        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado"));

        if (peticion.getCorreo() != null && !peticion.getCorreo().isEmpty()
                && !usuario.getCorreo().equals(peticion.getCorreo())) {
            if (usuarioRepository.existsByCorreo(peticion.getCorreo())) {
                return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: ¡El correo ya está en uso!"));
            }
            usuario.setCorreo(peticion.getCorreo());
        }

        if (peticion.getFotoPerfil() != null) {
            usuario.setFotoPerfil(peticion.getFotoPerfil());
        }

        usuarioRepository.save(usuario);

        // Simular un RespuestaJwt con los nuevos datos (foto truncada si existe)
        DetallesUsuarioImpl detallesUsuario = (DetallesUsuarioImpl) autenticacion.getPrincipal();
        List<String> rolesList = detallesUsuario.getAuthorities().stream()
                .map(item -> item.getAuthority()).collect(Collectors.toList());

        String tokenNuevo = utilidadesJwt.generarTokenJwt(autenticacion); // Se mantiene el token o se regenera

        return ResponseEntity.ok(new com.farmacia.inventario.payload.response.RespuestaPerfil(
                tokenNuevo,
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getCorreo(),
                rolesList,
                usuario.getFotoPerfil()));
    }

    @PutMapping("/perfil/password")
    public ResponseEntity<?> cambiarPassword(
            @RequestBody com.farmacia.inventario.payload.request.PeticionPassword peticion) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        String nombreUsuario = autenticacion.getName();

        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado"));

        if (!codificador.matches(peticion.getContrasenaActual(), usuario.getContrasena())) {
            return ResponseEntity.badRequest().body(new RespuestaMensaje("Error: La contraseña actual es incorrecta."));
        }

        usuario.setContrasena(codificador.encode(peticion.getNuevaContrasena()));
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(new RespuestaMensaje("Contraseña actualizada exitosamente."));
    }
}
