package com.cyberalcon.controller;

import com.cyberalcon.dto.LoginRequest;
import com.cyberalcon.dto.LoginResponse;
import com.cyberalcon.service.AuthService;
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

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        log.info("Login API triggered for username: {}", loginRequest.getUsername());
        return ResponseEntity.ok(authService.validateCredentials(loginRequest));
    }
}
