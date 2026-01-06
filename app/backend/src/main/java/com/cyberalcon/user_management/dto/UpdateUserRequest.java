package com.cyberalcon.user_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Email
    @NotBlank
    private String email;

    @NotNull
    private UserType userType;   // INTERNAL / CLIENT

    private Long clientId;       // only for CLIENT users

    @NotBlank
    private String roles;

    private boolean active;
}
