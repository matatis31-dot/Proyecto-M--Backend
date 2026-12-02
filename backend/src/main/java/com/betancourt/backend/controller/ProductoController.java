package com.betancourt.backend.controller;

import com.betancourt.backend.model.Producto;
import com.betancourt.backend.repository.ProductoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoRepository repositorio;

    public ProductoController(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Producto> listar() {
        return repositorio.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto datos) {
        datos.setId_producto(null);
        return repositorio.save(datos);
    }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Integer id, @Valid @RequestBody Producto datos) {
        Producto existente = buscar(id);
        existente.setNombre(datos.getNombre());
        existente.setCantidad(datos.getCantidad());
        if (datos.getPrecio() != null) existente.setPrecio(datos.getPrecio());
        if (datos.getEstado() != null) existente.setEstado(datos.getEstado());
        return repositorio.save(existente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        repositorio.delete(buscar(id));
    }

    private Producto buscar(Integer id) {
        return repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }
}