package com.cyberalcon.service;

import com.cyberalcon.dto.LoginRequest;
import com.cyberalcon.dto.LoginResponse;
import com.cyberalcon.entity.UserAccount;
import com.cyberalcon.repository.UserAccountRepository;
import com.cyberalcon.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserAccountRepository userRepo;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse validateCredentials(LoginRequest request) {

        log.info("Login attempt for user: {}", request.getUsername());

        UserAccount user = userRepo.findByUsername(request.getUsername())
                .orElse(null);

        if (user == null) {
            log.warn("User '{}' not found", request.getUsername());
            return new LoginResponse(false, "Invalid username or password");
        }

        log.info("DB hash = {}", user.getPasswordHash());
        log.info("Incoming password = {}", request.getPassword());

        boolean match = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

        log.info("Match result = {}", match);

        if (!match) {
            return new LoginResponse(false, "Invalid username or password");
        }

        // Todo : Jwt implementation
        String token = "abc";

        return new LoginResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                true,
                "Login successful",
                token
        );

    }
}
