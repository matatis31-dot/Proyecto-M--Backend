package com.betancourt.backend.dto;

import jakarta.validation.constraints.NotNull;

public class UserStatusUpdateDTO {
    @NotNull(message = "El estado es obligatorio")
    private Boolean isActive;

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}