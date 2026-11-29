package com.betancourt.backend.model;

import com.betancourt.backend.domain.enums.UserRole;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String firstName;

    @Column(name = "apellido", nullable = false, length = 100)
    private String lastName;

    @Column(name = "correo", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "telefono", length = 30)
    private String phone;

    @Column(name = "pass", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 40)
    private UserRole role = UserRole.CLIENTE;

    @Column(name = "estado", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Usuario() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Compatibilidad con el módulo de autenticación existente
    public Integer getIdusuario() { return id == null ? null : id.intValue(); }
    public void setIdusuario(Integer idusuario) { this.id = idusuario == null ? null : idusuario.longValue(); }
    public String getNombre() { return firstName; }
    public void setNombre(String nombre) { this.firstName = nombre; }
    public String getApellido() { return lastName; }
    public void setApellido(String apellido) { this.lastName = apellido; }
    public String getTelefono() { return phone; }
    public void setTelefono(String telefono) { this.phone = telefono; }
    public String getCorreo() { return email; }
    public void setCorreo(String correo) { this.email = correo; }
    public String getPass() { return passwordHash; }
    public void setPass(String pass) { this.passwordHash = pass; }
    public Boolean getEstado() { return isActive; }
    public void setEstado(Boolean estado) { this.isActive = estado; }
    public String getRol() { return role == null ? null : role.name(); }
    public void setRol(String rol) { this.role = UserRole.valueOf(rol); }

    public static UsuarioBuilder builder() { return new UsuarioBuilder(); }

    public static class UsuarioBuilder {
        private final Usuario u = new Usuario();
        public UsuarioBuilder id(Long id) { u.setId(id); return this; }
        public UsuarioBuilder firstName(String firstName) { u.setFirstName(firstName); return this; }
        public UsuarioBuilder lastName(String lastName) { u.setLastName(lastName); return this; }
        public UsuarioBuilder email(String email) { u.setEmail(email); return this; }
        public UsuarioBuilder phone(String phone) { u.setPhone(phone); return this; }
        public UsuarioBuilder passwordHash(String passwordHash) { u.setPasswordHash(passwordHash); return this; }
        public UsuarioBuilder role(UserRole role) { u.setRole(role); return this; }
        public UsuarioBuilder isActive(Boolean isActive) { u.setIsActive(isActive); return this; }
        public Usuario build() { return u; }
    }
}