package com.betancourt.backend.dto;

import jakarta.validation.constraints.Email;

public class UserUpdateDTO {
    private String firstName;
    private String lastName;

    @Email(message = "Correo inválido")
    private String email;

    private String phone;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}