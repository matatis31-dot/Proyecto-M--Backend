package com.betancourt.backend.dto.calificaciones;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalificacionResponseDTO(
        Long id,
        String proveedor,
        LocalDate fecha,
        Integer tiempo,
        Integer calidad,
        Integer cumplimiento,
        Integer precio,
        BigDecimal promedio
) {
}
