package com.cyberalcon.audit.service.impl;

import com.cyberalcon.audit.dto.LoginStatus;
import com.cyberalcon.audit.entity.LoginAudit;
import com.cyberalcon.audit.repository.LoginAuditRepository;
import com.cyberalcon.audit.service.LoginAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginAuditServiceImpl implements LoginAuditService {

    private final LoginAuditRepository loginAuditRepository;

    @Override
    public void recordLoginAttempt(Long userId, LoginStatus status, String clientIp, String clientDevice) {
        try {
            LoginAudit audit = LoginAudit.builder()
                    .userId(userId)
                    .status(status)
                    .clientIp(clientIp)
                    .clientDevice(clientDevice)
                    .loginDtime(LocalDateTime.now())
                    .build();

            loginAuditRepository.save(audit);

            log.debug(
                    "Login audit saved successfully [userId={}, status={}, ip={}]",
                    userId,
                    status,
                    clientIp
            );

        } catch (Exception ex) {

            log.error(
                    "Failed to record login audit [userId={}, status={}]",
                    userId,
                    status,
                    ex
            );
        }
    }
}
