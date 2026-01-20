package com.cyberalcon.user_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor

public class UserListResponse {


    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private UserType userType;
    private String clientName;
    private boolean active;
    private LocalDateTime createdAt;
    private boolean canReactivate;

    public UserListResponse(
            Long id,
            String username,
            String email,
            String firstName,
            String lastName,
            UserType userType,
            String clientName,
            boolean active,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
        this.clientName = clientName;
        this.active = active;
        this.createdAt = createdAt;
    }
}
