package com.betancourt.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betancourt.backend.dto.servicios.ActualizarEstadoServicioDTO;
import com.betancourt.backend.dto.servicios.ServicioAsignadoRequestDTO;
import com.betancourt.backend.dto.servicios.ServicioAsignadoResponseDTO;
import com.betancourt.backend.dto.servicios.TrabajadorServicioDTO;
import com.betancourt.backend.service.TrabajoAsignadoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/servicios")
public class TrabajoAsignadoController {

    private final TrabajoAsignadoService trabajoService;

    public TrabajoAsignadoController(TrabajoAsignadoService trabajoService) {
        this.trabajoService = trabajoService;
    }

    @GetMapping
    public ResponseEntity<List<ServicioAsignadoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(trabajoService.listarTodos());
    }

    @GetMapping("/trabajadores")
    public ResponseEntity<List<TrabajadorServicioDTO>> listarTrabajadores() {
        return ResponseEntity.ok(trabajoService.listarTrabajadores());
    }

    @GetMapping("/mis-trabajos")
    public ResponseEntity<List<ServicioAsignadoResponseDTO>> listarMisTrabajos(
            @AuthenticationPrincipal UserDetails usuarioActual) {
        return ResponseEntity.ok(trabajoService.listarDelTrabajador(usuarioActual.getUsername()));
    }

    @PostMapping
    public ResponseEntity<ServicioAsignadoResponseDTO> crear(
            @Valid @RequestBody ServicioAsignadoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trabajoService.crear(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ServicioAsignadoResponseDTO> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoServicioDTO request,
            @AuthenticationPrincipal UserDetails usuarioActual) {
        return ResponseEntity.ok(
                trabajoService.actualizarEstado(id, request, usuarioActual.getUsername()));
    }
}
