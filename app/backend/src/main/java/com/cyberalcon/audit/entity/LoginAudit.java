package com.cyberalcon.audit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "login_audit")
public class LoginAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "login_dtime")
    private LocalDateTime loginDtime;

    @Column(name = "status")
    private String status;   // SUCCESS / FAILURE

    @Column(name = "client_ip")
    private String clientIp;

    @Column(name = "client_device")
    private String clientDevice;
}
