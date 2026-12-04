package com.betancourt.backend.dto.proveedor;

public record ProveedorResponseDTO(
    Integer idProveedor,
    String nit,
    String nombreEmpresa,
    String telefonoContacto,
    String correoContacto,
    Integer calificacion,
    String direccion,
    Boolean estado
) {}