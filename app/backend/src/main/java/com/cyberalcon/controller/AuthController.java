package com.cyberalcon.controller;

import com.cyberalcon.dto.ApiResponse;
import com.cyberalcon.dto.LoginRequest;
import com.cyberalcon.dto.LoginResponse;
import com.cyberalcon.security.JwtUtil;
import com.cyberalcon.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login API triggered for username: {}", loginRequest.getUsername());

        LoginResponse loginData = authService.validateCredentials(loginRequest);

        // Add token after success
        String token = jwtUtil.generateToken(
                loginData.getUsername(),
                loginData.getRoles()
        );

        loginData.setToken(token);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Login successful", loginData)
        );
    }
}
