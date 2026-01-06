package com.cyberalcon.audit.service;

import com.cyberalcon.auth.audit.dto.LoginStatus;
import com.cyberalcon.auth.audit.entity.LoginAudit;
import com.cyberalcon.auth.audit.service.impl.LoginAuditServiceImpl;
import com.cyberalcon.auth.audit.repository.LoginAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginAuditServiceImplTest {

    @Mock
    private LoginAuditRepository loginAuditRepository;

    @InjectMocks
    private LoginAuditServiceImpl loginAuditService;

    private Long userId;
    private String ip;
    private String device;

    @BeforeEach
    void setUp() {
        userId = 1L;
        ip = "192.168.xxx.xxx";
        device = "Chrome / Windows";
    }

    @Test
    void shouldSaveLoginAuditSuccessfully() {
        // when
        loginAuditService.recordLoginAttempt(
                userId,
                LoginStatus.SUCCESS,
                ip,
                device
        );

        // then
        ArgumentCaptor<LoginAudit> captor = ArgumentCaptor.forClass(LoginAudit.class);
        verify(loginAuditRepository, times(1)).save(captor.capture());

        LoginAudit savedAudit = captor.getValue();

        assertThat(savedAudit.getUserId()).isEqualTo(userId);
        assertThat(savedAudit.getStatus()).isEqualTo(LoginStatus.SUCCESS);
        assertThat(savedAudit.getClientIp()).isEqualTo(ip);
        assertThat(savedAudit.getClientDevice()).isEqualTo(device);
        assertThat(savedAudit.getLoginDtime()).isNotNull();
    }

    @Test
    void shouldNotThrowExceptionWhenSaveFails() {
        // given
        doThrow(new RuntimeException("DB down"))
                .when(loginAuditRepository)
                .save(any(LoginAudit.class));

        // when / then (no exception expected)
        loginAuditService.recordLoginAttempt(
                userId,
                LoginStatus.FAILURE,
                ip,
                device
        );

        verify(loginAuditRepository, times(1)).save(any(LoginAudit.class));
    }
}
