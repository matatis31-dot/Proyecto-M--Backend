package com.betancourt.backend.dto.proveedor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que envía el formulario de proveedores de React. */
public record ProveedorRequestDTO(

    @NotBlank(message = "El NIT es obligatorio")
    @Size(max = 20, message = "El NIT no puede superar los 20 caracteres")
    String nit,

    @NotBlank(message = "El nombre del proveedor es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
    String telefono,

    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
    String correo,

    @Size(max = 100, message = "La ciudad no puede superar los 100 caracteres")
    String ciudad,

    // Opcional: si no se envía queda "Activo"
    @Pattern(regexp = "Activo|Pendiente|Inactivo", message = "El estado debe ser Activo, Pendiente o Inactivo")
    String estado
) {}
