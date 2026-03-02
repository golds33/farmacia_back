package com.farmacia.inventario.security;

import com.farmacia.inventario.security.jwt.PuntoEntradaAuthJwt;
import com.farmacia.inventario.security.jwt.FiltroTokenAuth;
import com.farmacia.inventario.security.services.ServicioDetallesUsuarioImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class ConfiguracionSeguridadWeb {
    @Autowired
    ServicioDetallesUsuarioImpl servicioDetallesUsuario;

    @Autowired
    private PuntoEntradaAuthJwt manejadorNoAutorizado;

    @Bean
    public FiltroTokenAuth filtroTokenAuthJwt() {
        return new FiltroTokenAuth();
    }

    @Bean
    public DaoAuthenticationProvider proveedorAutenticacion() {
        DaoAuthenticationProvider proveedorAuth = new DaoAuthenticationProvider(servicioDetallesUsuario);
        proveedorAuth.setPasswordEncoder(codificadorContrasena());

        return proveedorAuth;
    }

    @Bean
    public AuthenticationManager gestorAutenticacion(AuthenticationConfiguration configAuth) throws Exception {
        return configAuth.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(request -> {
            var corsConfig = new org.springframework.web.cors.CorsConfiguration();
            corsConfig.setAllowedOrigins(java.util.List.of("http://localhost:4200"));
            corsConfig.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
            corsConfig.setAllowedHeaders(java.util.List.of("*"));
            return corsConfig;
        })).csrf(csrf -> csrf.disable())
                .exceptionHandling(excepcion -> excepcion.authenticationEntryPoint(manejadorNoAutorizado))
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/test/**").permitAll()
                        .anyRequest().authenticated());

        http.authenticationProvider(proveedorAutenticacion());
        http.addFilterBefore(filtroTokenAuthJwt(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
