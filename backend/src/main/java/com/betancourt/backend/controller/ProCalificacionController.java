package com.betancourt.backend.controller;

import com.betancourt.backend.model.ProCalificacion;
import com.betancourt.backend.repository.ProCalificacionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/calificaciones")
@CrossOrigin(origins = "*")
public class ProCalificacionController {

    private final ProCalificacionRepository repository;

    public ProCalificacionController(ProCalificacionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ProCalificacion> listar() {
        return repository.findAll();
    }

    @PostMapping
    public ProCalificacion crear(@RequestBody ProCalificacion calificacion) {
        return repository.save(calificacion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProCalificacion> actualizar(@PathVariable Long id, @RequestBody ProCalificacion datos) {
        return repository.findById(id).map(existente -> {
            existente.setProveedor(datos.getProveedor());
            existente.setFecha(datos.getFecha());
            existente.setTiempo(datos.getTiempo());
            existente.setCalidad(datos.getCalidad());
            existente.setCumplimiento(datos.getCumplimiento());
            existente.setPrecio(datos.getPrecio());
            existente.setPromedio(datos.getPromedio());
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