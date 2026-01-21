package com.cyberalcon.resetpassword.service;

import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.resetpassword.entity.PasswordResetToken;
import com.cyberalcon.resetpassword.repository.PasswordResetTokenRepository;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.resetpassword.service.impl.PasswordResetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PasswordResetServiceImplTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    private UserAccount mockUser;
    private PasswordResetToken mockToken;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        mockUser = new UserAccount();
        mockUser.setId(10L);
        mockUser.setEmail("user@test.com");
        mockUser.setFirstName("John");
        mockUser.setPasswordHash("hashedOldPassword");

        mockToken = new PasswordResetToken();
        mockToken.setId(1L);
        mockToken.setUser(mockUser);
        mockToken.setToken("valid-token");
        mockToken.setExpiresAt(LocalDateTime.now().plusHours(24));
        mockToken.setUsed(false);
    }


    @Test
    void shouldInitiatePasswordResetSuccessfully() {

        when(userAccountRepository.findById(10L))
                .thenReturn(Optional.of(mockUser));

        doNothing().when(tokenRepository)
                .invalidateAllActiveTokens(10L);

        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenReturn(mockToken);

        doNothing().when(emailService)
                .sendPasswordResetEmail(anyString(), anyString(), anyString());

        assertDoesNotThrow(() ->
                passwordResetService.initiatePasswordReset(10L)
        );

        verify(tokenRepository, times(1))
                .invalidateAllActiveTokens(10L);

        verify(emailService, times(1))
                .sendPasswordResetEmail(eq("user@test.com"), eq("John"), contains("reset-password"));
    }


    @Test
    void shouldFailWhenUserNotFoundForInitiateReset() {

        when(userAccountRepository.findById(99L))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> passwordResetService.initiatePasswordReset(99L)
        );

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void shouldResetPasswordSuccessfully() {

        when(tokenRepository.findByToken("valid-token"))
                .thenReturn(Optional.of(mockToken));

        when(passwordEncoder.matches("oldPass", "hashedOldPassword"))
                .thenReturn(true);

        when(passwordEncoder.encode("newPass"))
                .thenReturn("hashedNewPassword");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenReturn(mockUser);

        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenReturn(mockToken);

        assertDoesNotThrow(() ->
                passwordResetService.resetPassword("valid-token", "oldPass", "newPass")
        );

        verify(userAccountRepository, times(1)).save(mockUser);
        verify(tokenRepository, times(1)).save(mockToken);
        assertTrue(mockToken.isUsed());
    }


    @Test
    void shouldFailWhenTokenNotFound() {

        when(tokenRepository.findByToken("invalid-token"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> passwordResetService.resetPassword("invalid-token", "old", "new")
        );

        assertEquals("Reset link expired", ex.getMessage());
    }


    @Test
    void shouldFailWhenTokenAlreadyUsed() {

        mockToken.setUsed(true);

        when(tokenRepository.findByToken("valid-token"))
                .thenReturn(Optional.of(mockToken));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> passwordResetService.resetPassword("valid-token", "old", "new")
        );

        assertEquals("Reset link already used", ex.getMessage());
    }

    @Test
    void shouldFailWhenTokenExpired() {

        mockToken.setExpiresAt(LocalDateTime.now().minusHours(1));

        when(tokenRepository.findByToken("valid-token"))
                .thenReturn(Optional.of(mockToken));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> passwordResetService.resetPassword("valid-token", "old", "new")
        );

        assertEquals("Reset link expired", ex.getMessage());
    }


    @Test
    void shouldFailWhenOldPasswordIncorrect() {

        when(tokenRepository.findByToken("valid-token"))
                .thenReturn(Optional.of(mockToken));

        when(passwordEncoder.matches("wrongOld", "hashedOldPassword"))
                .thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> passwordResetService.resetPassword("valid-token", "wrongOld", "new")
        );

        assertEquals("Old password is incorrect", ex.getMessage());
    }
}
