package com.betancourt.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EstadoPedidoRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "Recibido|Cancelado", message = "El estado debe ser Recibido o Cancelado")
        String estado) {
}
