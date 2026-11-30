package com.betancourt.backend.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Nombre del atributo donde se deja el motivo por el que se rechazó el token (lo lee el AuthenticationEntryPoint). */
    public static final String ATRIBUTO_ERROR_JWT = "jwt_error";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7).trim();

        try {
            final String correo = jwtService.extractUsername(jwt);

            if (correo != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Los permisos se leen SIEMPRE de la base de datos (no del token):
                // si el SUPER_ADMIN cambia el rol o desactiva a alguien, se aplica en la siguiente petición.
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(correo);

                if (!userDetails.isEnabled()) {
                    request.setAttribute(ATRIBUTO_ERROR_JWT, "Tu usuario está inactivo. Comunícate con el administrador.");
                } else if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (ExpiredJwtException ex) {
            request.setAttribute(ATRIBUTO_ERROR_JWT, "La sesión expiró. Inicia sesión nuevamente.");
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            request.setAttribute(ATRIBUTO_ERROR_JWT, "Token inválido. Inicia sesión nuevamente.");
        }

        filterChain.doFilter(request, response);
    }
}
