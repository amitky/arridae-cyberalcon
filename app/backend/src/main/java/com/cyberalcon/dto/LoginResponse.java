package com.cyberalcon.dto;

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
    private boolean success;
    private String message;
    private String token;

    public LoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}