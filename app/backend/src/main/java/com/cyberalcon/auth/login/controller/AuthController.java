package com.cyberalcon.auth.login.controller;

import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.auth.login.dto.ChangePasswordRequest;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.auth.login.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.cyberalcon.auth.audit.utils.RequestUtils.getClientIp;
import static com.cyberalcon.auth.audit.utils.RequestUtils.getClientDevice;

/**
 * AuthController
 *
 * Responsible for handling authentication-related APIs.
 * This controller acts only as an orchestration layer:
 *  - Accepts requests
 *  - Delegates authentication logic to service
 *  - Generates JWT after successful login
 *
 * No business logic or database access should exist here.
 */
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final JwtUtil jwtUtil;

    // Login API
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest httpRequest) {

        log.info("Login API triggered");
        log.debug("Login API triggered for username: {}", loginRequest.getUsername());

        // Delegate authentication and audit handling to service layer
        LoginResponse loginData = authService.validateCredentials(
                loginRequest,
                getClientIp(httpRequest), // Extract client IP
                getClientDevice(httpRequest)); // Extract user-agent / device info

        // ONLY generate token if NOT force password change
        if (!loginData.isForcePasswordChange()) {
            String token = jwtUtil.generateToken(
                    loginData.getUsername(),
                    loginData.getRoles(),
                    loginData.getUserType(),
                    loginData.getClientId()
            );
            loginData.setToken(token);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Login successful", loginData));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader("X-Username") String username
    ) {
        authService.changePassword(username, request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Password changed successfully", null)
        );
    }

}
