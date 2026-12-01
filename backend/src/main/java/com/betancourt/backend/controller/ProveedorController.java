package com.betancourt.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betancourt.backend.dto.proveedor.ProveedorRequestDTO;
import com.betancourt.backend.service.ProveedorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Proveedores", description = "Gestión de los proveedores de repuestos. Roles: SUPER_ADMIN, ADMIN")
@RestController
@RequestMapping("/api/v1/proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @Operation(summary = "Listar proveedores", description = "Devuelve todos los proveedores registrados.")
    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(proveedorService.listarTodos());
    }

    @Operation(summary = "Consultar un proveedor", description = "Busca un proveedor por su id. Responde 404 si no existe.")
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(
            @Parameter(description = "Id del proveedor", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(proveedorService.obtenerPorId(id));
    }

    @Operation(summary = "Crear proveedor", description = "Registra un proveedor nuevo. Los datos se validan. Responde 201.")
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody ProveedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.crear(dto));
    }

    @Operation(summary = "Actualizar proveedor", description = "Reemplaza los datos del proveedor indicado.")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Id del proveedor", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProveedorRequestDTO dto) {
        return ResponseEntity.ok(proveedorService.actualizar(id, dto));
    }

    @Operation(summary = "Eliminar proveedor", description = "Elimina el proveedor. Responde 204 sin contenido.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Id del proveedor", example = "1") @PathVariable Long id) {
        proveedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}