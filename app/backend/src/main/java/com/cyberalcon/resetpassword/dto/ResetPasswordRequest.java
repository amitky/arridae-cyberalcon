package com.cyberalcon.resetpassword.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotBlank
    private String token;

    @NotBlank
    private String oldPassword;

    @NotBlank
    private String newPassword;
}
