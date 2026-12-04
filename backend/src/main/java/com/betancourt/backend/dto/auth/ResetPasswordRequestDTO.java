package com.betancourt.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResetPasswordRequestDTO(
        @NotBlank(message = "El token de recuperación es obligatorio")
        String token,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,128}$",
                message = "La contraseña debe tener entre 12 y 128 caracteres, con mayúscula, minúscula y número")
        String nuevaContrasena
) {
}
