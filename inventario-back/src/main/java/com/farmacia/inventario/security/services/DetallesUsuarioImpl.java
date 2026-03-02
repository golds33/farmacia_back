package com.farmacia.inventario.security.services;

import com.farmacia.inventario.model.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class DetallesUsuarioImpl implements UserDetails {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nombreUsuario;
    private String correo;

    @JsonIgnore
    private String contrasena;

    private Collection<? extends GrantedAuthority> autoridades;

    public DetallesUsuarioImpl(Long id, String nombreUsuario, String correo, String contrasena,
            Collection<? extends GrantedAuthority> autoridades) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.autoridades = autoridades;
    }

    public static DetallesUsuarioImpl construir(Usuario usuario) {
        List<GrantedAuthority> autoridades = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre().name()))
                .collect(Collectors.toList());

        return new DetallesUsuarioImpl(
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getCorreo(),
                usuario.getContrasena(),
                autoridades);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autoridades;
    }

    public Long getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String getPassword() {
        return contrasena;
    }

    @Override
    public String getUsername() {
        return nombreUsuario;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        DetallesUsuarioImpl usuario = (DetallesUsuarioImpl) o;
        return Objects.equals(id, usuario.id);
    }
}
