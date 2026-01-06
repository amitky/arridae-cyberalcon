package com.cyberalcon.resetpassword.service.impl;

import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.resetpassword.entity.PasswordResetToken;
import com.cyberalcon.resetpassword.repository.PasswordResetTokenRepository;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.resetpassword.service.PasswordResetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final int TOKEN_EXPIRY_HOURS = 24;

    @Override
    public void initiatePasswordReset(Long userId) {

        log.info("Initiating password reset for userId={}", userId);

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Invalidate old tokens
        tokenRepository.invalidateAllActiveTokens(user.getId());

        // Generate secure token
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(token);
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS));
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        // Build reset link
        String resetLink =
                "http://localhost:4200/reset-password?token=" + token;

        emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), resetLink);

        log.info("Password reset link sent to {}", user.getEmail());
    }

//

    @Override
    @Transactional
    public void resetPassword(
            String token,
            String oldPassword,
            String newPassword) {

        // Validate token
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("Reset link expired"));

        if (resetToken.isUsed()) {
            throw new BusinessException("Reset link already used");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Reset link expired");
        }

        // Get user
        UserAccount user = resetToken.getUser();

        // Validate old password
        boolean isOldPasswordCorrect = passwordEncoder.matches(
                oldPassword,
                user.getPasswordHash()
        );

        if (!isOldPasswordCorrect) {
            throw new BusinessException("Old password is incorrect");
        }

        // Encode & update new password
        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        user.setFirstLogin(false);
        userAccountRepository.save(user);

        // Invalidate token (single-use)
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Password reset successful for userId={}", user.getId());
    }

}
