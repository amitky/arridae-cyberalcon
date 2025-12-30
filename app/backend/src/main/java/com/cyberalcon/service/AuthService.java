package com.cyberalcon.service;

import com.cyberalcon.audit.dto.LoginStatus;
import com.cyberalcon.audit.service.LoginAuditService;
import com.cyberalcon.dto.LoginRequest;
import com.cyberalcon.dto.LoginResponse;
import com.cyberalcon.entity.UserAccount;
import com.cyberalcon.exception.LoginFailedException;
import com.cyberalcon.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserAccountRepository userRepo;
    private final BCryptPasswordEncoder passwordEncoder;
    private final LoginAuditService loginAuditService;

    // Validates login credentials and records audit entries.
    public LoginResponse validateCredentials(LoginRequest request, String clientIp, String userAgent) {

        log.info("Login attempt received into service layer");
        log.debug("Login attempt for username: {}", request.getUsername());

        UserAccount user = userRepo.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    log.warn("Login failed: user not found");
                    return new LoginFailedException("Invalid username or password");
                });

        // Soft-deleted user check
        if (!user.isActive()) {
            log.warn("Login blocked: inactive (soft-deleted) user [{}]", user.getUsername());

            loginAuditService.recordLoginAttempt(
                    user.getId(),
                    LoginStatus.FAILURE,
                    clientIp,
                    userAgent
            );

            throw new LoginFailedException("User account is inactive. Please contact administrator.");
        }

        // Locked user check (future-proof)
        if (user.isLocked()) {
            log.warn("Login blocked: locked user [{}]", user.getUsername());

            loginAuditService.recordLoginAttempt(
                    user.getId(),
                    LoginStatus.FAILURE,
                    clientIp,
                    userAgent
            );

            throw new LoginFailedException("User account is locked.");
        }

        // Password verification
        boolean passwordMatchResult = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

        if (!passwordMatchResult) {
            log.warn("Login failed: invalid password for username ");

            // FAILURE AUDIT
            loginAuditService.recordLoginAttempt(
                    user.getId(),
                    LoginStatus.FAILURE,
                    clientIp,
                    userAgent
            );
            throw new LoginFailedException("Invalid username or password");
        }

        log.info("Login successful ");

        // SUCCESS AUDIT
        try {
            loginAuditService.recordLoginAttempt(
                    user.getId(),
                    LoginStatus.SUCCESS,
                    clientIp,
                    userAgent
            );
        } catch (Exception ex) {
            log.error("Login audit failed for userId={}", user.getId(), ex);
        }

        // Update last login timestamp
        user.setLastLoginAt(LocalDateTime.now());
        userRepo.save(user);

        return new LoginResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                null // token will be added in controller
        );

    }
}
