package com.farmacia.inventario.security;

import com.farmacia.inventario.model.ERol;
import com.farmacia.inventario.model.Rol;
import com.farmacia.inventario.model.Usuario;
import com.farmacia.inventario.repository.RolRepository;
import com.farmacia.inventario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        crearRoles();
        crearAdmin();
    }

    private void crearRoles() {
        if (rolRepository.count() == 0) {
            Rol rolUsuario = new Rol();
            rolUsuario.setNombre(ERol.ROL_USUARIO);
            rolRepository.save(rolUsuario);

            Rol rolGerente = new Rol();
            rolGerente.setNombre(ERol.ROL_GERENTE);
            rolRepository.save(rolGerente);

            Rol rolAdmin = new Rol();
            rolAdmin.setNombre(ERol.ROL_ADMIN);
            rolRepository.save(rolAdmin);

            System.out.println("Roles inicializados exitosamente.");
        }
    }

    private void crearAdmin() {
        if (!usuarioRepository.existsByNombreUsuario("admin")) {
            Usuario admin = new Usuario();
            admin.setNombreUsuario("admin");
            admin.setCorreo("admin@farmaciavincarmen.com");
            admin.setContrasena(encoder.encode("admin123456"));

            Set<Rol> roles = new HashSet<>();
            Rol adminRole = rolRepository.findByNombre(ERol.ROL_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Error: Rol no encontrado."));
            roles.add(adminRole);

            admin.setRoles(roles);
            usuarioRepository.save(admin);

            System.out.println("Administrador creado exitosamente (User: admin - Pass: admin123456)");
        }
    }
}
