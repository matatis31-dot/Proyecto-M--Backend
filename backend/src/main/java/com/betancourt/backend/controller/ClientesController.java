package com.betancourt.backend.controller;

import com.betancourt.backend.domain.enums.EstadoCliente;
import com.betancourt.backend.dto.Clientes.ClienteRequestDTO;
import com.betancourt.backend.dto.Clientes.ClienteResponseDTO;
import com.betancourt.backend.service.ClientesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clientes", description = "Gestión de clientes del taller y su estado (ACTIVO / INACTIVO). Roles: SUPER_ADMIN, ADMIN, AUXILIAR")
@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClientesController {

    private final ClientesService clientesService;

    public ClientesController(ClientesService clientesService) {
        this.clientesService = clientesService;
    }

    @Operation(summary = "Listar clientes", description = "Devuelve todos los clientes registrados.")
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listarClientes() {
        return ResponseEntity.ok(clientesService.listarClientes());
    }

    @Operation(summary = "Consultar un cliente", description = "Busca un cliente por su id. Responde 404 si no existe.")
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obtenerPorId(
            @Parameter(description = "Id del cliente", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(clientesService.obtenerPorId(id));
    }

    @Operation(summary = "Crear cliente", description = "Registra un cliente nuevo. Responde 201 con el cliente creado.")
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> crearCliente(@RequestBody ClienteRequestDTO requestDTO) {
        ClienteResponseDTO creado = clientesService.guardarCliente(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar cliente", description = "Reemplaza los datos del cliente indicado.")
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> actualizarCliente(
            @Parameter(description = "Id del cliente", example = "1") @PathVariable Long id,
            @RequestBody ClienteRequestDTO requestDTO) {
        return ResponseEntity.ok(clientesService.actualizarCliente(id, requestDTO));
    }

    @Operation(summary = "Cambiar estado del cliente", description = "Activa o desactiva un cliente. Valores: ACTIVO o INACTIVO.")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ClienteResponseDTO> cambiarEstado(
            @Parameter(description = "Id del cliente", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado", example = "INACTIVO") @RequestParam EstadoCliente estado) {
        return ResponseEntity.ok(clientesService.cambiarEstado(id, estado));
    }

    @Operation(summary = "Eliminar cliente", description = "Elimina el cliente. Responde 204 sin contenido.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(
            @Parameter(description = "Id del cliente", example = "1") @PathVariable Long id) {
        clientesService.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }
}