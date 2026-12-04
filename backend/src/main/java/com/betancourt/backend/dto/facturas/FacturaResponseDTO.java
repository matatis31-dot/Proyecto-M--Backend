package com.betancourt.backend.dto.facturas;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FacturaResponseDTO(
        Long id,
        String proveedor,
        String numeroFactura,
        LocalDate fecha,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        String formaPago,
        String estado
) {
}
