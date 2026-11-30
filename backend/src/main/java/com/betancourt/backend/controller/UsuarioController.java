package com.betancourt.backend.controller;

import com.betancourt.backend.domain.enums.UserRole;
import com.betancourt.backend.dto.user.*;
import com.betancourt.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Usuarios y roles", description = "Gestión de los colaboradores del taller (solo SUPER_ADMIN)")
@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Crear usuario", description = "Solo correos del dominio del taller. La contraseña se guarda cifrada con BCrypt.")
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.createUser(dto));
    }

    @Operation(summary = "Listar usuarios", description = "Filtros opcionales: role e isActive. Paginado.")
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> listUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return ResponseEntity.ok(usuarioService.listUsers(role, isActive, pageable));
    }

    @Operation(summary = "Consultar un usuario")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.getUserById(id));
    }

    @Operation(summary = "Editar datos básicos del usuario")
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO dto) {
        return ResponseEntity.ok(usuarioService.updateUser(id, dto));
    }

    @Operation(summary = "Activar o desactivar usuario", description = "Un usuario inactivo no puede iniciar sesión ni usar un token anterior.")
    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponseDTO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateDTO dto,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(usuarioService.changeStatus(id, dto.getIsActive(), currentUser.getUsername()));
    }

    @Operation(summary = "Cambiar el rol de un usuario", description = "Define a qué módulos puede entrar. El cambio aplica desde su siguiente petición.")
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponseDTO> changeRole(
            @PathVariable Long id,
            @Valid @RequestBody UserRoleUpdateDTO dto,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(usuarioService.changeRole(id, dto.getRole(), currentUser.getUsername()));
    }
}
