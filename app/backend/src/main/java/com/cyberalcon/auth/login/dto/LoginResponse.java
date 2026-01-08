package com.cyberalcon.auth.login.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String username;
    private String email;
    private String roles;
    private String token;
    private String userType;
    private Long clientId;
    private boolean forcePasswordChange;
}