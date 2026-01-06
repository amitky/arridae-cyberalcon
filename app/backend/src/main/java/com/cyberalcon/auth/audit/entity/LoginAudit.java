package com.cyberalcon.auth.audit.entity;

import com.cyberalcon.auth.audit.dto.LoginStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "login_audit")
@Builder
public class LoginAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "login_dtime", nullable = false, updatable = false)
    private LocalDateTime loginDtime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20 )
    private LoginStatus status;   // SUCCESS / FAILURE

    @Column(name = "client_ip", length = 45)
    private String clientIp;

    @Column(name = "client_device", length = 255)
    private String clientDevice;

    @PrePersist
    protected void onCreate() {
        this.loginDtime = LocalDateTime.now();
    }
}
