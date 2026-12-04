package com.betancourt.backend.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betancourt.backend.domain.enums.UserRole;
import com.betancourt.backend.dto.servicios.ActualizarEstadoServicioDTO;
import com.betancourt.backend.dto.servicios.ServicioAsignadoRequestDTO;
import com.betancourt.backend.dto.servicios.ServicioAsignadoResponseDTO;
import com.betancourt.backend.dto.servicios.TrabajadorServicioDTO;
import com.betancourt.backend.model.TrabajoAsignado;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.TrabajoAsignadoRepository;
import com.betancourt.backend.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class TrabajoAsignadoService {

    private final TrabajoAsignadoRepository trabajoRepository;
    private final UsuarioRepository usuarioRepository;

    public TrabajoAsignadoService(
            TrabajoAsignadoRepository trabajoRepository,
            UsuarioRepository usuarioRepository) {
        this.trabajoRepository = trabajoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ServicioAsignadoResponseDTO> listarTodos() {
        return trabajoRepository.findAllByOrderByFechaAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicioAsignadoResponseDTO> listarDelTrabajador(String email) {
        return trabajoRepository.findAllByTrabajador_EmailOrderByFechaAsc(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TrabajadorServicioDTO> listarTrabajadores() {
        return usuarioRepository.findAllByRoleInAndIsActiveTrue(List.of(UserRole.TRABAJADOR, UserRole.MECANICO))
                .stream()
                .map(usuario -> new TrabajadorServicioDTO(
                        usuario.getId(),
                        nombreCompleto(usuario),
                        usuario.getEmail()))
                .toList();
    }

    @Transactional
    public ServicioAsignadoResponseDTO crear(ServicioAsignadoRequestDTO request) {
        Usuario trabajador = usuarioRepository.findById(request.trabajadorId())
                .filter(this::esTrabajadorActivo)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró un trabajador activo con el identificador indicado."));

        TrabajoAsignado trabajo = new TrabajoAsignado();
        trabajo.setServicio(request.servicio().trim());
        trabajo.setDescripcion(request.descripcion().trim());
        trabajo.setFecha(request.fecha());
        trabajo.setEstado("Pendiente");
        trabajo.setTrabajador(trabajador);
        return toResponse(trabajoRepository.save(trabajo));
    }

    @Transactional
    public ServicioAsignadoResponseDTO actualizarEstado(
            Long id,
            ActualizarEstadoServicioDTO request,
            String emailActual) {
        TrabajoAsignado trabajo = trabajoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio asignado no encontrado: " + id));
        Usuario usuarioActual = usuarioRepository.findByEmail(emailActual)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario autenticado."));

        if (usuarioActual.getRole() == UserRole.TRABAJADOR
                && !trabajo.getTrabajador().getId().equals(usuarioActual.getId())) {
            throw new AccessDeniedException("No puedes actualizar un servicio asignado a otro trabajador.");
        }

        trabajo.setEstado(request.estado());
        return toResponse(trabajoRepository.save(trabajo));
    }

    private boolean esTrabajadorActivo(Usuario usuario) {
        return Boolean.TRUE.equals(usuario.getIsActive())
                && (usuario.getRole() == UserRole.TRABAJADOR || usuario.getRole() == UserRole.MECANICO);
    }

    private String nombreCompleto(Usuario usuario) {
        return usuario.getFirstName() + " " + usuario.getLastName();
    }

    private ServicioAsignadoResponseDTO toResponse(TrabajoAsignado trabajo) {
        return new ServicioAsignadoResponseDTO(
                trabajo.getId(),
                trabajo.getServicio(),
                trabajo.getDescripcion(),
                nombreCompleto(trabajo.getTrabajador()),
                trabajo.getFecha(),
                trabajo.getEstado());
    }
}
