package com.betancourt.backend.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betancourt.backend.dto.LoginRequest;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.UsuarioRepository;
import com.betancourt.backend.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Autenticación", description = "Inicio de sesión con JWT y consulta de la sesión actual")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository,
                          JwtService jwtService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Iniciar sesión",
            description = "Valida correo y contraseña. Devuelve un JWT, el rol de acceso y la fecha en que expira la sesión.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        // Si el JSON llega incompleto respondemos 401 (no 500)
        if (loginRequest.getCorreo() == null || loginRequest.getPassword() == null) {
            return credencialesInvalidas();
        }

        // Los correos se guardan en minúscula y sin espacios
        String correo = loginRequest.getCorreo().trim().toLowerCase();

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(correo);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();

            boolean passwordCorrecta = passwordEncoder.matches(loginRequest.getPassword(), usuario.getPasswordHash());

            if (passwordCorrecta && Boolean.TRUE.equals(usuario.getIsActive())) {
                String token = jwtService.generateToken(usuario.getEmail(), usuario.getRole().name());
                return ResponseEntity.ok(construirSesion(usuario, token));
            }
        }

        // Correo inexistente, contraseña incorrecta o usuario inactivo: el mismo mensaje en los tres casos
        return credencialesInvalidas();
    }

    @Operation(summary = "Sesión actual",
            description = "Devuelve los datos del usuario autenticado y cuándo vence su token. Requiere el header Authorization: Bearer <token>.")
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal UserDetails currentUser,
                                @RequestHeader("Authorization") String authHeader) {
        Usuario usuario = usuarioRepository.findByEmail(currentUser.getUsername()).orElse(null);
        if (usuario == null) {
            return credencialesInvalidas();
        }
        String token = authHeader.substring(7).trim();
        return ResponseEntity.ok(construirSesion(usuario, token));
    }

    // Respuesta de sesión: token + identidad + rol de acceso + tiempo de sesión
    private Map<String, Object> construirSesion(Usuario usuario, String token) {
        Map<String, Object> sesion = new LinkedHashMap<>();
        sesion.put("mensaje", "Inicio de sesión exitoso");
        sesion.put("token", token);
        sesion.put("tokenType", "Bearer");
        sesion.put("id", usuario.getId());
        sesion.put("nombre", usuario.getFirstName());
        sesion.put("apellido", usuario.getLastName());
        sesion.put("correo", usuario.getEmail());
        sesion.put("role", usuario.getRole().name());
        sesion.put("expiresAt", jwtService.extractExpiration(token).toInstant().toString()); // ISO-8601
        sesion.put("sessionMinutes", jwtService.getExpirationMinutes());
        return sesion;
    }

    private ResponseEntity<Map<String, Object>> credencialesInvalidas() {
        String mensaje = "Correo o contraseña incorrectos";
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 401);
        body.put("detail", mensaje);
        body.put("mensaje", mensaje);
        return ResponseEntity.status(401).body(body);
    }
}
