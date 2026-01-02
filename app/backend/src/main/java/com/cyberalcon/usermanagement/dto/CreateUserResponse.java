package com.cyberalcon.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CreateUserResponse {

    private Long id;
    private String username;
    private String email;
    private UserType userType;
    private String clientName;
    private boolean active;
    private LocalDateTime createdAt;
    private Long createdBy;
}
