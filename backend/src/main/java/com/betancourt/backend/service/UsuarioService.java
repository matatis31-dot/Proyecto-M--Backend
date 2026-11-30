package com.betancourt.backend.service;

import com.betancourt.backend.domain.enums.UserRole;
import com.betancourt.backend.dto.user.*;
import com.betancourt.backend.exception.BusinessRuleException;
import com.betancourt.backend.exception.ResourceNotFoundException;
import com.betancourt.backend.model.*;
import com.betancourt.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Dominio de correo permitido para los colaboradores (application.properties -> app.dominio-correo)
    @Value("${app.dominio-correo:betancourt.com}")
    private String dominioCorreo;

    // ------------------------------------------------------------------ CREAR
    @Transactional
    public UserResponseDTO createUser(UserCreateDTO dto) {
        UserRole rol = dto.getRole();

        if (rol == UserRole.SUPER_ADMIN) {
            throw new BusinessRuleException("El SUPER_ADMIN no se puede crear desde este endpoint.");
        }
        if (rol == UserRole.CLIENTE) {
            throw new BusinessRuleException(
                    "Los clientes del taller se gestionan en el módulo de Clientes. Aquí solo se crean usuarios del personal.");
        }

        // Solo correos del dominio del taller (ej. @betancourt.com)
        String correo = normalizarCorreo(dto.getEmail());
        if (usuarioRepository.existsByEmail(correo)) {
            throw new BusinessRuleException("Ya existe un usuario registrado con ese correo.");
        }

        Usuario usuario = Usuario.builder()
                .firstName(dto.getFirstName().trim())
                .lastName(dto.getLastName().trim())
                .email(correo)
                .phone(dto.getPhone())
                // La contraseña NUNCA se guarda en texto plano: se guarda el hash BCrypt
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .role(rol)
                .isActive(true)
                .build();

        // Todo colaborador tiene perfil de empleado. Si el frontend no lo envía, se crea uno con un cargo por defecto.
        EmployeeProfileDTO p = dto.getEmployeeProfile();
        String cargo = p != null && p.getJobTitle() != null && !p.getJobTitle().isBlank()
                ? p.getJobTitle().trim()
                : cargoPorDefecto(rol);

        EmployeeProfile perfil = EmployeeProfile.builder()
                .user(usuario)
                .jobTitle(cargo)
                .specialty(p != null ? p.getSpecialty() : null)
                .hireDate(p != null ? p.getHireDate() : null)
                .isAvailable(p != null && p.getIsAvailable() != null ? p.getIsAvailable() : Boolean.TRUE)
                .notes(p != null ? p.getNotes() : null)
                .build();
        usuario.setEmployeeProfile(perfil);

        return mapToResponse(usuarioRepository.save(usuario));
    }

    // ------------------------------------------------------------------ CONSULTAR
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario solicitado."));
        return mapToResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> listUsers(UserRole role, Boolean isActive, Pageable pageable) {
        Page<Usuario> users;

        if (role != null && isActive != null) {
            users = usuarioRepository.findByRoleAndIsActive(role, isActive, pageable);
        } else if (role != null) {
            users = usuarioRepository.findByRole(role, pageable);
        } else if (isActive != null) {
            users = usuarioRepository.findByIsActive(isActive, pageable);
        } else {
            users = usuarioRepository.findAll(pageable);
        }

        return users.map(this::mapToResponse);
    }

    // ------------------------------------------------------------------ ACTUALIZAR
    @Transactional
    public UserResponseDTO updateUser(Long id, UserUpdateDTO dto) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario solicitado."));

        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new BusinessRuleException("No se puede modificar el SUPER_ADMIN desde este módulo.");
        }

        if (dto.getEmail() != null) {
            String correo = normalizarCorreo(dto.getEmail());
            usuarioRepository.findByEmail(correo).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessRuleException("Ese correo electrónico ya está registrado.");
                }
            });
            user.setEmail(correo);
        }

        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName().trim());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName().trim());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone().trim());

        return mapToResponse(usuarioRepository.save(user));
    }

    // ------------------------------------------------------------------ ESTADO (activar / desactivar)
    @Transactional
    public UserResponseDTO changeStatus(Long id, Boolean isActive, Long currentUserId) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario solicitado."));

        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new BusinessRuleException("No se puede cambiar el estado del SUPER_ADMIN.");
        }
        if (user.getId().equals(currentUserId) && !isActive) {
            throw new BusinessRuleException("No puedes desactivar tu propia cuenta.");
        }

        user.setIsActive(isActive);
        return mapToResponse(usuarioRepository.save(user));
    }

    @Transactional
    public UserResponseDTO changeStatus(Long id, Boolean isActive, String currentUserEmail) {
        Usuario currentUser = usuarioRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
        return changeStatus(id, isActive, currentUser.getId());
    }

    // ------------------------------------------------------------------ ROL (gestión de permisos)
    @Transactional
    public UserResponseDTO changeRole(Long id, UserRole nuevoRol, String currentUserEmail) {
        Usuario user = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario solicitado."));
        Usuario actual = usuarioRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));

        if (user.getId().equals(actual.getId())) {
            throw new BusinessRuleException("No puedes cambiar tu propio rol.");
        }
        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new BusinessRuleException("No se puede cambiar el rol del SUPER_ADMIN.");
        }
        if (nuevoRol == UserRole.SUPER_ADMIN) {
            throw new BusinessRuleException("El rol SUPER_ADMIN no se puede asignar desde este módulo.");
        }
        if (nuevoRol == UserRole.CLIENTE) {
            throw new BusinessRuleException("El rol CLIENTE no aplica para el personal del taller.");
        }

        user.setRole(nuevoRol);
        return mapToResponse(usuarioRepository.save(user));
    }

    // ------------------------------------------------------------------ AUXILIARES
    /** Pasa el correo a minúscula, sin espacios, y exige que sea del dominio del taller. */
    private String normalizarCorreo(String correo) {
        String limpio = correo.trim().toLowerCase();
        String sufijo = "@" + dominioCorreo.trim().toLowerCase();
        if (!limpio.endsWith(sufijo)) {
            throw new BusinessRuleException("El correo debe pertenecer al dominio " + sufijo + " del taller.");
        }
        return limpio;
    }

    private String cargoPorDefecto(UserRole rol) {
        return switch (rol) {
            case ADMIN -> "Administrador";
            case ADMINISTRATIVO -> "Administrativo";
            case AUXILIAR -> "Auxiliar";
            case MECANICO -> "Mecánico";
            default -> "Colaborador";
        };
    }

    private UserResponseDTO mapToResponse(Usuario u) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(u.getId());
        dto.setFirstName(u.getFirstName());
        dto.setLastName(u.getLastName());
        dto.setEmail(u.getEmail());
        dto.setPhone(u.getPhone());
        dto.setRole(u.getRole());
        dto.setIsActive(u.getIsActive());
        dto.setCargo(u.getEmployeeProfile() != null ? u.getEmployeeProfile().getJobTitle() : null);
        dto.setCreatedAt(u.getCreatedAt());
        dto.setUpdatedAt(u.getUpdatedAt());
        return dto;
    }
}
