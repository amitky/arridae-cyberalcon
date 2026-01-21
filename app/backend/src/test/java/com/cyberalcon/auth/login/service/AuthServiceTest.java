package com.cyberalcon.auth.login.service;

import com.cyberalcon.auth.audit.dto.LoginStatus;
import com.cyberalcon.auth.audit.service.LoginAuditService;
import com.cyberalcon.auth.login.dto.ChangePasswordRequest;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.exception.LoginFailedException;
import com.cyberalcon.user_management.dto.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

    private UserAccount user;

    @BeforeEach
    void setUp() {
        user = new UserAccount();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPasswordHash("hashedPassword");
        user.setActive(true);
        user.setLocked(false);
        user.setFirstLogin(false);
        user.setUserType(UserType.INTERNAL);
        user.setRoles("ADMIN");
    }


    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("rawPass");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPass", "hashedPassword")).thenReturn(true);

        LoginResponse response =
                authService.validateCredentials(request, "1.1.1.1", "Chrome");

        assertThat(response.getUsername()).isEqualTo("john");
        assertThat(response.isForcePasswordChange()).isFalse();

        verify(loginAuditService, times(1))
                .recordLoginAttempt(1L, LoginStatus.SUCCESS, "1.1.1.1", "Chrome");

        verify(userRepo, times(1)).save(any(UserAccount.class));
    }

    @Test
    void shouldFailWhenUserNotFound() {

        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");

        when(userRepo.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(LoginFailedException.class, () ->
                authService.validateCredentials(request, "ip", "device")
        );

        verifyNoInteractions(loginAuditService);
        verify(userRepo, never()).save(any());
    }

    @Test
    void shouldFailWhenUserInactive() {

        user.setActive(false);

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));

        LoginRequest request = new LoginRequest();
        request.setUsername("john");

        assertThrows(LoginFailedException.class, () ->
                authService.validateCredentials(request, "ip", "device")
        );

        verify(loginAuditService).recordLoginAttempt(
                1L, LoginStatus.FAILURE, "ip", "device");
    }

    @Test
    void shouldFailWhenPasswordIncorrect() {

        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("wrong");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashedPassword")).thenReturn(false);

        assertThrows(LoginFailedException.class, () ->
                authService.validateCredentials(request, "ip", "device")
        );

        verify(loginAuditService)
                .recordLoginAttempt(1L, LoginStatus.FAILURE, "ip", "device");
    }

    @Test
    void shouldForcePasswordChangeOnFirstLogin() {

        user.setFirstLogin(true);

        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("rawPass");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPass", "hashedPassword")).thenReturn(true);

        LoginResponse response =
                authService.validateCredentials(request, "ip", "device");

        assertThat(response.isForcePasswordChange()).isTrue();
        verify(loginAuditService, never())
                .recordLoginAttempt(any(), any(), any(), any());
    }


    @Test
    void shouldChangePasswordSuccessfully() {

        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setOldPassword("old");
        req.setNewPassword("new");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.matches("new", "hashedPassword")).thenReturn(false);
        when(passwordEncoder.encode("new")).thenReturn("newHashed");

        authService.changePassword("john", req);

        ArgumentCaptor<UserAccount> captor =
                ArgumentCaptor.forClass(UserAccount.class);

        verify(userRepo).save(captor.capture());

        UserAccount saved = captor.getValue();
        assertThat(saved.getPasswordHash()).isEqualTo("newHashed");
        assertThat(saved.isFirstLogin()).isFalse();
    }

    @Test
    void shouldFailWhenOldPasswordIncorrect() {

        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setOldPassword("bad");
        req.setNewPassword("new");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad", "hashedPassword")).thenReturn(false);

        assertThrows(LoginFailedException.class, () ->
                authService.changePassword("john", req)
        );

        verify(userRepo, never()).save(any());
    }

    @Test
    void shouldFailWhenNewPasswordSameAsOld() {

        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setOldPassword("old");
        req.setNewPassword("same");

        when(userRepo.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.matches("same", "hashedPassword")).thenReturn(true);

        assertThrows(BusinessException.class, () ->
                authService.changePassword("john", req)
        );

        verify(userRepo, never()).save(any());
    }
}
