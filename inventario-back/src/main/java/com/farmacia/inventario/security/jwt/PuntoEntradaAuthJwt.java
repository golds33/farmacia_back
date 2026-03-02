package com.farmacia.inventario.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class PuntoEntradaAuthJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(PuntoEntradaAuthJwt.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException excepcionAuth)
            throws IOException, ServletException {
        logger.error("Error de no autorizado: {}", excepcionAuth.getMessage());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        final Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("estado", HttpServletResponse.SC_UNAUTHORIZED);
        cuerpo.put("error", "No Autorizado");
        cuerpo.put("mensaje", excepcionAuth.getMessage());
        cuerpo.put("ruta", request.getServletPath());

        final ObjectMapper mapeador = new ObjectMapper();
        mapeador.writeValue(response.getOutputStream(), cuerpo);
    }
}
