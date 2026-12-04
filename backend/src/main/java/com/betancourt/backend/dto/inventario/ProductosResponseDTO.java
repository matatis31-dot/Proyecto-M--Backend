package com.betancourt.backend.dto.inventario;

public record ProductosResponseDTO(
        Integer idProducto,
        String nombre,
        Integer cantidad,
        Double precio,
        String estado
) {
}
