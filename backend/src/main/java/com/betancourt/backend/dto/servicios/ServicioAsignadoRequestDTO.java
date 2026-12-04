package com.betancourt.backend.dto.servicios;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ServicioAsignadoRequestDTO(
        @NotBlank(message = "El nombre del servicio es obligatorio")
        @Size(max = 120, message = "El nombre del servicio no puede superar los 120 caracteres")
        String servicio,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
        String descripcion,

        @NotNull(message = "Debes seleccionar un trabajador")
        @Positive(message = "El trabajador seleccionado no es válido")
        Long trabajadorId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha
) {
}
