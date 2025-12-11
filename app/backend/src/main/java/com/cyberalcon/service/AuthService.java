package com.cyberalcon.service;

import com.cyberalcon.dto.LoginRequest;
import com.cyberalcon.dto.LoginResponse;
import com.cyberalcon.entity.UserAccount;
import com.cyberalcon.exception.LoginFailedException;
import com.cyberalcon.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserAccountRepository userRepo;

    private final BCryptPasswordEncoder passwordEncoder;

    public LoginResponse validateCredentials(LoginRequest request) {

        log.info("Login attempt for user: {}", request.getUsername());

        UserAccount user = userRepo.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    log.warn("Login failed: user '{}' not found", request.getUsername());
                    return new LoginFailedException("Invalid username or password");
                });

        boolean passwordMatchResult = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

        if (!passwordMatchResult) {
            log.warn("Login failed: invalid password for username '{}'", request.getUsername());
            throw new LoginFailedException("Invalid username or password");
        }

        log.info("Login successful for username: {}", request.getUsername());

        return new LoginResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                null // token will be added in controller
        );

    }
}
