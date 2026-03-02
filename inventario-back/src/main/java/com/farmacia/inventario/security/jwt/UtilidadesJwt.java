package com.farmacia.inventario.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.farmacia.inventario.security.services.DetallesUsuarioImpl;

import java.security.Key;
import java.util.Date;

@Component
public class UtilidadesJwt {
    private static final Logger logger = LoggerFactory.getLogger(UtilidadesJwt.class);

    @Value("${farmacia.app.jwtSecret}")
    private String jwtSecret;

    @Value("${farmacia.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    public String generarTokenJwt(Authentication authentication) {

        DetallesUsuarioImpl usuarioPrincipal = (DetallesUsuarioImpl) authentication.getPrincipal();

        return Jwts.builder()
                .setSubject((usuarioPrincipal.getUsername()))
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(obtenerClave(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key obtenerClave() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String obtenerNombreUsuarioDeJwtToken(String token) {
        return Jwts.parserBuilder().setSigningKey(obtenerClave()).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validarTokenJwt(String tokenAuth) {
        try {
            Jwts.parserBuilder().setSigningKey(obtenerClave()).build().parse(tokenAuth);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Token JWT inválido: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("El token JWT ha expirado: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("El token JWT no está soportado: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("Los claims del token JWT están vacíos: {}", e.getMessage());
        }

        return false;
    }
}
