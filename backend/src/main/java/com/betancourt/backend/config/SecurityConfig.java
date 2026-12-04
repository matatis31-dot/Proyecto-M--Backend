package com.betancourt.backend.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.betancourt.backend.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Necesario para que @PreAuthorize funcione en UsuarioController
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final List<String> origenesPermitidos;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          @Value("${app.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}") List<String> origenesPermitidos) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.origenesPermitidos = origenesPermitidos;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable()) // API sin cookies de sesión: la autenticación va en el header Authorization
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(authenticationEntryPoint()) // 401 en JSON
                    .accessDeniedHandler(accessDeniedHandler()))          // 403 en JSON
            .authorizeHttpRequests(auth -> auth
                // Peticiones previas de CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Login y documentación (Swagger)
                .requestMatchers(
                    "/api/auth/login",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v3/api-docs.yaml"
                ).permitAll()

                // ===== MATRIZ DE ROLES Y PERMISOS =====
                // Usuarios y trabajadores: solo SUPER_ADMIN
                .requestMatchers("/api/v1/users/**", "/api/v1/workers/**")
                    .hasRole("SUPER_ADMIN")

                // Proveedores, pedidos, facturas y calificaciones
                .requestMatchers(
                    "/api/v1/proveedores/**",
                    "/api/pedidos/**",
                    "/api/facturas/**",
                    "/api/calificaciones/**"
                )
                    .hasAnyRole("SUPER_ADMIN", "ADMIN")

                // Clientes y vehículos
                .requestMatchers("/api/clientes/**", "/api/vehiculos/**")
                    .hasAnyRole("SUPER_ADMIN", "ADMIN", "AUXILIAR")

                // Inventario
                .requestMatchers("/api/productos", "/api/productos/**")
                    .hasAnyRole("SUPER_ADMIN", "ADMIN")

                // Trabajos asignados
                .requestMatchers(HttpMethod.GET, "/api/servicios/mis-trabajos")
                    .hasAnyRole("SUPER_ADMIN", "MECANICO", "TRABAJADOR")
                .requestMatchers(HttpMethod.GET, "/api/servicios/trabajadores", "/api/servicios")
                    .hasAnyRole("SUPER_ADMIN", "MECANICO")
                .requestMatchers(HttpMethod.POST, "/api/servicios")
                    .hasAnyRole("SUPER_ADMIN", "MECANICO")
                .requestMatchers(HttpMethod.PATCH, "/api/servicios/**")
                    .hasAnyRole("SUPER_ADMIN", "MECANICO", "TRABAJADOR")

                // Inventario
                .requestMatchers("/api/v1/inventario/**")
                    .hasAnyRole("SUPER_ADMIN", "ADMIN", "ADMINISTRATIVO")

                // Servicios y asignaciones
                .requestMatchers("/api/v1/servicios/**", "/api/v1/asignaciones/**")
                    .hasAnyRole("SUPER_ADMIN", "ADMIN", "MECANICO")

                // Cualquier otra petición (ej. /api/auth/me) requiere estar autenticado
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** 401: no hay token, venció, es inválido o el usuario está inactivo. */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            Object motivo = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_JWT);
            String detalle = (motivo != null)
                    ? motivo.toString()
                    : "Debes iniciar sesión para acceder a este recurso.";
            escribirJson(response, HttpServletResponse.SC_UNAUTHORIZED, detalle);
        };
    }

    /** 403: el usuario está autenticado pero su rol no tiene permiso. */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) ->
                escribirJson(response, HttpServletResponse.SC_FORBIDDEN, "No tienes permisos para realizar esta acción.");
    }

    /** CORS: solo los orígenes del frontend configurados en app.cors.allowed-origins. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origenesPermitidos);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // Se escribe el JSON a mano para no depender de la versión de Jackson
    private static void escribirJson(HttpServletResponse response, int status, String detalle) throws java.io.IOException {
        String seguro = detalle.replace("\\", "\\\\").replace("\"", "\\\"");
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"status\":" + status + ",\"detail\":\"" + seguro + "\",\"mensaje\":\"" + seguro + "\"}");
    }
}
