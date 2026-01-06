package com.cyberalcon.user_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank
    private String username;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    private UserType userType;   // INTERNAL / CLIENT

    private Long clientId;       // required ONLY for CLIENT users

    @NotBlank
    private String roles;        // ADMIN / USER

    private boolean active = true;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull
    private Boolean forcePasswordReset;
}

