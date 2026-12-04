package com.betancourt.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import com.betancourt.backend.dto.auth.ResetPasswordRequestDTO;
import com.betancourt.backend.exception.BusinessRuleException;
import com.betancourt.backend.model.PasswordResetToken;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.PasswordResetTokenRepository;
import com.betancourt.backend.repository.UsuarioRepository;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final long REQUEST_COOLDOWN_SECONDS = 60;

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String senderAddress;
    private final String frontendResetUrl;
    private final long expirationMinutes;

    public PasswordResetService(
            UsuarioRepository usuarioRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String senderAddress,
            @Value("${app.password-reset.frontend-url}") String frontendResetUrl,
            @Value("${app.password-reset.expiration-minutes}") long expirationMinutes) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
        this.frontendResetUrl = frontendResetUrl;
        this.expirationMinutes = expirationMinutes;
    }

    @Transactional
    public void solicitarRestablecimiento(String correo) {
        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByEmail(correoNormalizado)
                .filter(usuario -> Boolean.TRUE.equals(usuario.getIsActive()))
                .ifPresent(this::crearYEnviarToken);
    }

    @Transactional
    public void restablecerContrasena(ResetPasswordRequestDTO request) {
        String hash = hashToken(request.token());
        PasswordResetToken token = tokenRepository.findByTokenHash(hash)
                .orElseThrow(this::tokenInvalido);

        Instant ahora = Instant.now();
        if (!token.getExpiresAt().isAfter(ahora)) {
            throw tokenInvalido();
        }

        Usuario usuario = token.getUsuario();
        usuario.setPasswordHash(passwordEncoder.encode(request.nuevaContrasena()));
        usuarioRepository.save(usuario);
        tokenRepository.delete(token);
    }

    private void crearYEnviarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        PasswordResetToken registro = tokenRepository.findByUsuario_Id(usuario.getId())
                .orElseGet(PasswordResetToken::new);

        if (registro.getCreatedAt() != null
                && registro.getCreatedAt().plusSeconds(REQUEST_COOLDOWN_SECONDS).isAfter(ahora)) {
            return;
        }

        String tokenPlano = crearTokenSeguro();
        registro.setUsuario(usuario);
        registro.setTokenHash(hashToken(tokenPlano));
        registro.setCreatedAt(ahora);
        registro.setExpiresAt(ahora.plusSeconds(expirationMinutes * 60));
        tokenRepository.save(registro);

        String enlace = UriComponentsBuilder.fromUriString(frontendResetUrl)
                .queryParam("token", tokenPlano)
                .build()
                .toUriString();

        SimpleMailMessage correo = new SimpleMailMessage();
        correo.setFrom(senderAddress);
        correo.setTo(usuario.getEmail());
        correo.setSubject("Recuperación de contraseña");
        correo.setText("Recibimos una solicitud para cambiar la contraseña de tu cuenta.\n\n"
                + "Abre este enlace para elegir una nueva contraseña (vence en "
                + expirationMinutes + " minutos):\n"
                + enlace + "\n\n"
                + "Si no solicitaste este cambio, puedes ignorar este mensaje.");
        try {
            mailSender.send(correo);
        } catch (MailException ex) {
            log.error("No se pudo enviar el correo de recuperación. Verifica la configuración SMTP.", ex);
        }
    }

    private String crearTokenSeguro() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se pudo calcular el hash del token de recuperación.", ex);
        }
    }

    private BusinessRuleException tokenInvalido() {
        return new BusinessRuleException("El enlace de recuperación no es válido o expiró. Solicita uno nuevo.");
    }
}
