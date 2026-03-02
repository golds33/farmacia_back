package com.farmacia.inventario.security.jwt;

import com.farmacia.inventario.security.services.ServicioDetallesUsuarioImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class FiltroTokenAuth extends OncePerRequestFilter {

    @Autowired
    private UtilidadesJwt utilidadesJwt;

    @Autowired
    private ServicioDetallesUsuarioImpl servicioDetallesUsuario;

    private static final Logger logger = LoggerFactory.getLogger(FiltroTokenAuth.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = analizarJwt(request);
            if (jwt != null && utilidadesJwt.validarTokenJwt(jwt)) {
                String nombreUsuario = utilidadesJwt.obtenerNombreUsuarioDeJwtToken(jwt);

                UserDetails detallesUsuario = servicioDetallesUsuario.loadUserByUsername(nombreUsuario);
                UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
                        detallesUsuario,
                        null,
                        detallesUsuario.getAuthorities());
                autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            }
        } catch (Exception e) {
            logger.error("No se puede establecer la autenticación del usuario: {}", e);
        }

        filterChain.doFilter(request, response);
    }

    private String analizarJwt(HttpServletRequest request) {
        String cabeceraAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(cabeceraAuth) && cabeceraAuth.startsWith("Bearer ")) {
            return cabeceraAuth.substring(7);
        }

        return null;
    }
}
