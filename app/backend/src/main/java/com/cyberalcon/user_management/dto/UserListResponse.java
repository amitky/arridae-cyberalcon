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
}
