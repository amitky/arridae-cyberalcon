package com.cyberalcon.user_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CreateUserResponse {

    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private UserType userType;
    private String clientName;
    private boolean active;
    private LocalDateTime createdAt;
    private Long createdBy;
}
