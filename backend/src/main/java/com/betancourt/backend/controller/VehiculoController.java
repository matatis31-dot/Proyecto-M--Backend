package com.betancourt.backend.controller;

import com.betancourt.backend.service.ClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final ClienteService servicio;

    public VehiculoController(ClienteService servicio) {
        this.servicio = servicio;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarVehiculo(id);
    }
}