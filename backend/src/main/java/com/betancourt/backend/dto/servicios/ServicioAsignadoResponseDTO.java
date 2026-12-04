package com.betancourt.backend.dto.servicios;

import java.time.LocalDate;

public record ServicioAsignadoResponseDTO(
        Long id,
        String servicio,
        String descripcion,
        String trabajador,
        LocalDate fecha,
        String estado
) {
}
