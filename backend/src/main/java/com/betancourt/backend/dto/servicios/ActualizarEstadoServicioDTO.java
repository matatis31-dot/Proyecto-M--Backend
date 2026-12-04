package com.betancourt.backend.dto.servicios;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ActualizarEstadoServicioDTO(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "Pendiente|Asignado|Finalizado", message = "El estado del servicio no es válido")
        String estado
) {
}
