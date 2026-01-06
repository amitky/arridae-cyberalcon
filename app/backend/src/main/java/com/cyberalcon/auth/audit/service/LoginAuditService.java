package com.cyberalcon.auth.audit.service;

import com.cyberalcon.auth.audit.dto.LoginStatus;

public interface LoginAuditService {
    void recordLoginAttempt(
            Long userId,
            LoginStatus status,
            String clientIp,
            String clientDevice
    );
}
