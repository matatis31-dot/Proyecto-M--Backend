package com.betancourt.backend.dto.proveedor;

public record ProveedorResponseDTO(
     Long id,
     String nit,
     String nombre,
     String telefono,
     String correo,
     String ciudad,
     String estado
) {}
