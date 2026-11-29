package com.betancourt.backend.dto;

public record ProveedorRequestDTO(
    String nit,
    String nombreEmpresa,
    String telefonoContacto,
    String correoContacto,
    String direccion,
    Boolean estado
) {}