package com.betancourt.backend.controller;

import com.betancourt.backend.domain.enums.UserRole;
import com.betancourt.backend.dto.EstadoServicioRequest;
import com.betancourt.backend.model.Servicio;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.ServicioRepository;
import com.betancourt.backend.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioRepository repositorio;
    private final UsuarioRepository usuarioRepository;

    public ServicioController(ServicioRepository repositorio, UsuarioRepository usuarioRepository) {
        this.repositorio = repositorio;
        this.usuarioRepository = usuarioRepository;
    }

    /** GET /api/servicios  o  GET /api/servicios?trabajador=Nombre */
    @GetMapping
    public List<Servicio> listar(@RequestParam(required = false) String trabajador) {
        return (trabajador == null || trabajador.isBlank())
                ? repositorio.findAll()
            : buscarPorTrabajador(trabajador.trim());
    }

    /** GET /api/servicios/mis-trabajos -> Devuelve solo los trabajos del trabajador autenticado */
   
    /** GET /api/servicios/mis-trabajos -> Devuelve solo los trabajos del trabajador autenticado */
    @GetMapping("/mis-trabajos")
    @PreAuthorize("hasAnyRole('TRABAJADOR', 'MECANICO', 'SUPER_ADMIN')")
    public List<Servicio> listarMisTrabajos(Authentication authentication) {
        if (authentication == null) {
            System.out.println("DEBUG mis-trabajos: authentication es NULL");
            return List.of();
        }

        String identificador = authentication.getName();
        System.out.println("DEBUG mis-trabajos -> authentication.getName(): " + identificador);

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(identificador).orElse(null);

        // Si el JWT guarda el ID en vez del email:
        if (usuario == null) {
            try {
                Long id = Long.parseLong(identificador);
                usuario = usuarioRepository.findById(id).orElse(null);
            } catch (NumberFormatException ignored) {}
        }

        if (usuario == null) {
            System.out.println("DEBUG mis-trabajos -> Usuario NO encontrado en BD para: " + identificador);
            return List.of();
        }

        String nombreCompleto = ((usuario.getFirstName() != null ? usuario.getFirstName() : "") + " " +
                (usuario.getLastName() != null ? usuario.getLastName() : "")).trim();

        System.out.println("DEBUG mis-trabajos -> Buscando en tabla servicios por: '" + nombreCompleto + "'");

        List<Servicio> encontrados = repositorio.findByTrabajadorIgnoreCase(nombreCompleto);

        if (encontrados.isEmpty() && usuario.getFirstName() != null) {
            encontrados = repositorio.findByTrabajadorIgnoreCase(usuario.getFirstName().trim());
        }
        if (encontrados.isEmpty()) {
            encontrados = repositorio.findByTrabajadorIgnoreCase(usuario.getEmail().trim());
        }

        System.out.println("DEBUG mis-trabajos -> Total encontrados: " + encontrados.size());
        return encontrados;
    }

    /** GET /api/servicios/trabajadores -> Lista únicamente los usuarios con rol TRABAJADOR */
    @GetMapping("/trabajadores")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MECANICO')")
    public List<Map<String, Object>> listarTrabajadores() {
        return usuarioRepository.findByRoleIn(List.of(UserRole.TRABAJADOR)).stream()
                .map(u -> {
                    String nombreCompleto = ((u.getFirstName() != null ? u.getFirstName() : "") + " " +
                            (u.getLastName() != null ? u.getLastName() : "")).trim();
                    if (nombreCompleto.isEmpty()) {
                        nombreCompleto = u.getEmail();
                    }
                    return Map.<String, Object>of(
                            "id", u.getId(),
                            "nombre", nombreCompleto,
                            "correo", u.getEmail()
                    );
                })
                .toList();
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
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'TRABAJADOR', 'MECANICO')")
    public Servicio cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoServicioRequest cuerpo) {
        Servicio servicio = repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        servicio.setEstado(cuerpo.estado());
        return repositorio.save(servicio);
    }

    private List<Servicio> buscarPorTrabajador(String trabajador) {
        return repositorio.findAll().stream()
                .filter(servicio -> servicio.getTrabajador() != null
                        && servicio.getTrabajador().equalsIgnoreCase(trabajador))
                .toList();
    }
}