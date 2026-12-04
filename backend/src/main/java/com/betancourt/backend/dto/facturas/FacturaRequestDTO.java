package com.betancourt.backend.dto.facturas;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FacturaRequestDTO(
        @NotBlank(message = "El proveedor es obligatorio")
        @Size(max = 100, message = "El proveedor no puede superar los 100 caracteres")
        String proveedor,

        @NotBlank(message = "El número de factura es obligatorio")
        @Size(max = 100, message = "El número de factura no puede superar los 100 caracteres")
        String numeroFactura,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "El subtotal es obligatorio")
        @DecimalMin(value = "0.00", message = "El subtotal no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "El subtotal debe tener máximo dos decimales")
        BigDecimal subtotal,

        @NotBlank(message = "La forma de pago es obligatoria")
        @Pattern(regexp = "Efectivo|Transferencia|Tarjeta|Crédito", message = "La forma de pago no es válida")
        String formaPago,

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "Pendiente|Pagada|Anulada", message = "El estado de la factura no es válido")
        String estado
) {
}
