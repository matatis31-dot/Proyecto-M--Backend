package com.betancourt.backend.controller;

import java.util.List;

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

import com.betancourt.backend.dto.inventario.ProductosRequestDTO;
import com.betancourt.backend.dto.inventario.ProductosResponseDTO;
import com.betancourt.backend.service.ProductosService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductosController {

    private final ProductosService productosService;

    public ProductosController(ProductosService productosService) {
        this.productosService = productosService;
    }

    @GetMapping
    public ResponseEntity<List<ProductosResponseDTO>> listar() {
        return ResponseEntity.ok(productosService.listar());
    }

    @PostMapping
    public ResponseEntity<ProductosResponseDTO> crear(@Valid @RequestBody ProductosRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProductosRequestDTO request) {
        return ResponseEntity.ok(productosService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productosService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
