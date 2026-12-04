package com.betancourt.backend.dto.calificaciones;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CalificacionRequestDTO(
        @NotBlank(message = "El proveedor es obligatorio")
        @Size(max = 100, message = "El proveedor no puede superar los 100 caracteres")
        String proveedor,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull @Min(1) @Max(5)
        Integer tiempo,

        @NotNull @Min(1) @Max(5)
        Integer calidad,

        @NotNull @Min(1) @Max(5)
        Integer cumplimiento,

        @NotNull @Min(1) @Max(5)
        Integer precio
) {
}
