package com.betancourt.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Cuerpo plano que envía el formulario de GestionClientes (propietario + vehículo). */
public record ClienteVehiculoRequest(
        Long vehiculoId, // solo en PUT: indica cuál vehículo del cliente se edita
        @NotBlank(message = "La cédula es obligatoria") String cedula,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El apellido es obligatorio") String apellido,
        @NotBlank(message = "El teléfono es obligatorio") String telefono,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") String correo,
        String estado,
        @NotBlank(message = "El tipo de vehículo es obligatorio") String tipoVehiculo,
        @NotBlank(message = "La placa es obligatoria") String placa,
        @NotBlank(message = "La marca es obligatoria") String marca,
        @NotBlank(message = "El modelo es obligatorio") String modelo,
        @NotBlank(message = "El color es obligatorio") String color) {
}
