package com.betancourt.backend.dto.user;

import com.betancourt.backend.domain.enums.UserRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserCreateDTO {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String lastName;

    // El dominio @betancourt.com se valida en UsuarioService (el dominio es configurable en application.properties)
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    private String email;

    @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
    private String phone;

    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{12,128}$",
             message = "La contraseña debe tener mínimo 12 caracteres, con mayúscula, minúscula y número")
    private String password;

    @NotNull(message = "El rol es obligatorio")
    private UserRole role;

    @Valid private ClientProfileDTO clientProfile;
    @Valid private EmployeeProfileDTO employeeProfile;
}
