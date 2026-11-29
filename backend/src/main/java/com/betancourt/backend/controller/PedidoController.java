package com.betancourt.backend.controller;

import com.betancourt.backend.dto.EstadoPedidoRequest;
import com.betancourt.backend.model.Pedido;
import com.betancourt.backend.repository.PedidoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoRepository repositorio;

    public PedidoController(PedidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Pedido> listar() {
        return repositorio.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@Valid @RequestBody Pedido datos) {
        datos.setIdpedido(null);
        datos.setEstado("Pendiente");
        return repositorio.save(datos);
    }

    /** PATCH /api/pedidos/{id}/estado  con cuerpo { "estado": "Recibido" | "Cancelado" }. */
    @PatchMapping("/{id}/estado")
    public Pedido cambiarEstado(@PathVariable Integer id, @Valid @RequestBody EstadoPedidoRequest cuerpo) {
        Pedido pedido = repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        String estadoActual = pedido.getEstado() == null ? "Pendiente" : pedido.getEstado();
        if (!"Pendiente".equals(estadoActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El pedido ya está " + estadoActual.toLowerCase() + " y no puede cambiar de estado");
        }
        pedido.setEstado(cuerpo.estado());
        return repositorio.save(pedido);
    }
}
