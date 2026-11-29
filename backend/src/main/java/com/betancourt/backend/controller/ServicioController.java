package com.betancourt.backend.controller;

import com.betancourt.backend.dto.EstadoServicioRequest;
import com.betancourt.backend.model.Servicio;
import com.betancourt.backend.repository.ServicioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioRepository repositorio;

    public ServicioController(ServicioRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** GET /api/servicios  o  GET /api/servicios?trabajador=trabajador 1 */
    @GetMapping
    public List<Servicio> listar(@RequestParam(required = false) String trabajador) {
        return (trabajador == null || trabajador.isBlank())
                ? repositorio.findAll()
                : repositorio.findByTrabajador(trabajador);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Servicio crear(@Valid @RequestBody Servicio datos) {
        datos.setId(null);
        datos.setEstado("Pendiente");
        return repositorio.save(datos);
    }

    /** PATCH /api/servicios/{id}  con cuerpo { "estado": "Asignado" } */
    @PatchMapping("/{id}")
    public Servicio cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoServicioRequest cuerpo) {
        Servicio servicio = repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        servicio.setEstado(cuerpo.estado());
        return repositorio.save(servicio);
    }
}