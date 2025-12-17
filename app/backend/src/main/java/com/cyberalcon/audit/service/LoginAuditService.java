package com.cyberalcon.audit.service;

import com.cyberalcon.audit.dto.LoginStatus;

public interface LoginAuditService {
    void recordLoginAttempt(
            Long userId,
            LoginStatus status,
            String clientIp,
            String clientDevice
    );
}
