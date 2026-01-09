package com.cyberalcon.auth.login.service;

import com.cyberalcon.auth.audit.dto.LoginStatus;
import com.cyberalcon.auth.audit.service.LoginAuditService;
import com.cyberalcon.auth.login.dto.ChangePasswordRequest;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.exception.LoginFailedException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.user_management.dto.UserType;
import jakarta.transaction.Transactional;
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

        if (user.getUserType() == UserType.CLIENT) {

            if (user.getClient() == null) {
                throw new LoginFailedException("Client configuration missing");
            }

            if (!user.getClient().getEnable()) {
                throw new LoginFailedException("Client is inactive. Please contact administrator.");
            }
        }

        log.info("Login successful ");

        if (user.isFirstLogin()) {

            log.info("First-time login detected for user [{}]. Forcing password change.",
                    user.getUsername());

            return new LoginResponse(
                    user.getUsername(),
                    user.getEmail(),
                    user.getRoles(),
                    null,          // NO TOKEN
                    user.getUserType().name(),
                    user.getClient() != null ? user.getClient().getId() : null,
                    true           // FORCE PASSWORD CHANGE
            );
        }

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
                null,  // token will be added in controller
                user.getUserType().name(), // IMPORTANT
                user.getClient() != null ? user.getClient().getId() : null,
                false
        );

    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {

        UserAccount user = userRepo.findByUsername(username)
                .orElseThrow(() -> new LoginFailedException("User not found"));

        // Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new LoginFailedException("Old password is incorrect");
        }

        // Prevent same password reuse
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            log.warn("Password change failed: new password same as old for user={}", username);
            throw new BusinessException("New password must be different from old password");
        }

        // Hash new password
        String newHashedPassword = passwordEncoder.encode(request.getNewPassword());

        user.setPasswordHash(newHashedPassword);
        user.setFirstLogin(false);   // MOST IMPORTANT
        user.setUpdatedAt(LocalDateTime.now());

        userRepo.save(user);

        log.info("Password changed successfully for user={}", username);
    }

}
