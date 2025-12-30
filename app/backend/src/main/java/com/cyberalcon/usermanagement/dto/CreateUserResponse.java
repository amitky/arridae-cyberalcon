package com.cyberalcon.usermanagement.dto;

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

    // TEMP PASSWORD (only for first time)
    private String temporaryPassword;

}
