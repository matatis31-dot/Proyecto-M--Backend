package com.betancourt.backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betancourt.backend.dto.auth.ForgotPasswordRequestDTO;
import com.betancourt.backend.dto.auth.ResetPasswordRequestDTO;
import com.betancourt.backend.service.PasswordResetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private static final String MENSAJE_SOLICITUD =
            "Si el correo está asociado a una cuenta activa, recibirás instrucciones para recuperar la contraseña.";

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> solicitarRestablecimiento(
            @Valid @RequestBody ForgotPasswordRequestDTO request) {
        passwordResetService.solicitarRestablecimiento(request.correo());
        return ResponseEntity.ok(Map.of("mensaje", MENSAJE_SOLICITUD));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> restablecerContrasena(
            @Valid @RequestBody ResetPasswordRequestDTO request) {
        passwordResetService.restablecerContrasena(request);
        return ResponseEntity.ok(Map.of("mensaje", "La contraseña se actualizó. Ya puedes iniciar sesión."));
    }
}
