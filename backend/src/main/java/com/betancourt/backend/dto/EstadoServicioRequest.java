package com.betancourt.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EstadoServicioRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "Pendiente|Asignado|Finalizado", message = "Estado no válido")
        String estado) {
}
