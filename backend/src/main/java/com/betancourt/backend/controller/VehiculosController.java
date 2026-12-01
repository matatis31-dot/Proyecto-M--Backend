package com.betancourt.backend.controller;

import com.betancourt.backend.repository.VehiculosRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Vehículos", description = "Operaciones sobre los vehículos de los clientes. Roles: SUPER_ADMIN, ADMIN, AUXILIAR")
@RestController
@RequestMapping("/api/vehiculos")
@CrossOrigin(origins = "*")
public class VehiculosController {

    private final VehiculosRepository vehiculosRepository;

    public VehiculosController(VehiculosRepository vehiculosRepository) {
        this.vehiculosRepository = vehiculosRepository;
    }

    @Operation(summary = "Eliminar vehículo",
            description = "Elimina un vehículo por su id. Responde 204 si se eliminó y 404 si no existe.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVehiculo(
            @Parameter(description = "Id del vehículo", example = "1") @PathVariable Long id) {
        if (!vehiculosRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        vehiculosRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}