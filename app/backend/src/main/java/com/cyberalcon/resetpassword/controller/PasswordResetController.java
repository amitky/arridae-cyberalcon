package com.cyberalcon.resetpassword.controller;

import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.resetpassword.dto.ResetPasswordRequest;
import com.cyberalcon.resetpassword.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    // Admin Action
    @PostMapping("/reset-password/{userId}")
    public ResponseEntity<ApiResponse<Void>> initiateReset(
            @PathVariable Long userId
    ) {
        passwordResetService.initiatePasswordReset(userId);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Reset link sent successfully", null)
        );
    }

    // User Action
    @PostMapping("/reset/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmReset(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getOldPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Password reset successful", null)
        );
    }
}
