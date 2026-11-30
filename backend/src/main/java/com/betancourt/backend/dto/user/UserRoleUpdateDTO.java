package com.betancourt.backend.dto.user;

import com.betancourt.backend.domain.enums.UserRole;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRoleUpdateDTO {
    @NotNull(message = "El rol es obligatorio")
    private UserRole role;
}
