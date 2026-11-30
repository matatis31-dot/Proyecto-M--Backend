package com.betancourt.backend.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Genera y valida los JWT del taller.
 *  - La clave y la duración de la sesión vienen de application.properties (jwt.secret / jwt.expiration-minutes).
 *  - El token lleva: subject = correo del usuario, claim "role" = rol de acceso, fecha de emisión y de expiración.
 */
@Service
public class JwtService {

    private static final String CLAIM_ROL = "role";

    private final SecretKey signingKey;
    private final long expirationMinutes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes:480}") long expirationMinutes) {
        // HS256 exige una clave de al menos 256 bits (32 bytes)
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("La propiedad jwt.secret debe tener al menos 32 caracteres.");
        }
        if (expirationMinutes <= 0) {
            throw new IllegalStateException("La propiedad jwt.expiration-minutes debe ser mayor que 0.");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
    }

    /** Crea el JWT con el correo (subject), el rol de acceso y el tiempo de sesión configurado. */
    public String generateToken(String username, String role) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .claim(CLAIM_ROL, role)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + expirationMinutes * 60_000L))
                .signWith(signingKey)
                .compact();
    }

    /** Lee y verifica la firma. Lanza ExpiredJwtException si el token ya venció y JwtException si es inválido. */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractAllClaims(token).get(CLAIM_ROL, String.class);
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public boolean isTokenValid(String token, String username) {
        Claims claims = extractAllClaims(token);
        return username != null
                && username.equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }
}
