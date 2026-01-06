package com.cyberalcon.service;

import com.cyberalcon.auth.audit.service.LoginAuditService;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.service.AuthService;
import com.cyberalcon.exception.LoginFailedException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userRepo;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private LoginAuditService loginAuditService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest request;
    private UserAccount user;

    private final String clientIp = "127.0.0.1";
    private final String userAgent = "JUnit-Test";

    @BeforeEach
    void setUp() {
        request = new LoginRequest("kanha02", "Kanha@02");

        user = new UserAccount();
        user.setId(1L);
        user.setUsername("kanha02");
        user.setEmail("kanha@cyberalcon.com");
        user.setPasswordHash("$2a$10$dummyhash");
        user.setRoles("ADMIN");
        user.setActive(true);
        user.setLocked(false);
    }

    // SUCCESS CASE
    @Test
    void validateCredentials_success() {

        when(userRepo.findByUsername("kanha02"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Kanha@02", user.getPasswordHash()))
                .thenReturn(true);

        LoginResponse response = authService.validateCredentials(request, clientIp, userAgent);

        assertNotNull(response);
        assertEquals("kanha02", response.getUsername());
        assertEquals("kanha@cyberalcon.com", response.getEmail());
        assertEquals("ADMIN", response.getRoles());

        verify(userRepo).findByUsername("kanha02");
        verify(passwordEncoder).matches("Kanha@02", user.getPasswordHash());
    }

    // USER NOT FOUND
    @Test
    void validateCredentials_userNotFound() {

        when(userRepo.findByUsername("kanha02"))
                .thenReturn(Optional.empty());

        LoginFailedException ex = assertThrows(
                LoginFailedException.class,
                () -> authService.validateCredentials(request, clientIp, userAgent)
        );

        assertEquals("Invalid username or password", ex.getMessage());

        verify(userRepo).findByUsername("kanha02");
        verifyNoInteractions(passwordEncoder);
    }

    // WRONG PASSWORD
    @Test
    void validateCredentials_wrongPassword() {

        when(userRepo.findByUsername("kanha02"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Kanha@02", user.getPasswordHash()))
                .thenReturn(false);

        LoginFailedException ex = assertThrows(
                LoginFailedException.class,
                () -> authService.validateCredentials(request, clientIp, userAgent)
        );

        assertEquals("Invalid username or password", ex.getMessage());

        verify(userRepo).findByUsername("kanha02");
        verify(passwordEncoder).matches("Kanha@02", user.getPasswordHash());
    }
}
