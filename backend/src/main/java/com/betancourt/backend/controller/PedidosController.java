package com.betancourt.backend.controller;

import com.betancourt.backend.dto.pedidos.PedidosRequestDTO;
import com.betancourt.backend.dto.pedidos.PedidosResponseDTO;
import com.betancourt.backend.service.PedidosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Pedidos", description = "Pedidos de repuestos a proveedores y seguimiento de su estado. Roles: SUPER_ADMIN, ADMIN")
@RestController
@RequestMapping("/api/pedidos")
public class PedidosController {

    private final PedidosService pedidosService;

    public PedidosController(PedidosService pedidosService) {
        this.pedidosService = pedidosService;
    }

    // 1. RECIBIR UN PEDIDO NUEVO DESDE REACT (POST /api/pedidos)
    @Operation(summary = "Crear pedido",
            description = "Registra un pedido de repuestos. El pedido nace siempre en estado 'Pendiente'. Responde 201.")
    @PostMapping
    public ResponseEntity<PedidosResponseDTO> crearPedido(@RequestBody PedidosRequestDTO request) {
        PedidosResponseDTO creado = pedidosService.crearPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // 2. ENVIAR TODOS LOS PEDIDOS A REACT PARA VERLOS (GET /api/pedidos)
    @Operation(summary = "Listar pedidos", description = "Devuelve todos los pedidos registrados.")
    @GetMapping
    public ResponseEntity<List<PedidosResponseDTO>> listarPedidos() {
        List<PedidosResponseDTO> pedidos = pedidosService.listarPedidos();
        return ResponseEntity.ok(pedidos);
    }

    // 3. ACTUALIZAR ESTADO DEL PEDIDO (PATCH /api/pedidos/{id}/estado)
    @Operation(summary = "Actualizar estado del pedido",
            description = "Cambia el estado del pedido. Estados usados por el sistema: Pendiente, Recibido, Cancelado.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Nuevo estado del pedido",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "Marcar como recibido", value = "{ \"estado\": \"Recibido\" }")))
    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidosResponseDTO> actualizarEstado(
            @Parameter(description = "Id del pedido", example = "1") @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        String nuevoEstado = body.get("estado");
        PedidosResponseDTO actualizado = pedidosService.actualizarEstado(id, nuevoEstado);
        return ResponseEntity.ok(actualizado);
    }
}