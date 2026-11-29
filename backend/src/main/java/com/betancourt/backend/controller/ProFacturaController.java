package com.betancourt.backend.controller;

import com.betancourt.backend.model.ProFactura;
import com.betancourt.backend.repository.ProFacturaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facturas")
@CrossOrigin(origins = "*")
public class ProFacturaController {

    private final ProFacturaRepository repository;

    public ProFacturaController(ProFacturaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ProFactura> listar() {
        return repository.findAll();
    }

    @PostMapping
    public ProFactura crear(@RequestBody ProFactura factura) {
        return repository.save(factura);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProFactura> actualizar(@PathVariable Long id, @RequestBody ProFactura datos) {
        return repository.findById(id).map(existente -> {
            existente.setProveedor(datos.getProveedor());
            existente.setNumeroFactura(datos.getNumeroFactura());
            existente.setFecha(datos.getFecha());
            existente.setSubtotal(datos.getSubtotal());
            existente.setIva(datos.getIva());
            existente.setTotal(datos.getTotal());
            existente.setFormaPago(datos.getFormaPago());
            existente.setEstado(datos.getEstado());
            return ResponseEntity.ok(repository.save(existente));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}