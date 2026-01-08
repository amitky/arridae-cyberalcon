package com.cyberalcon.client_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "verification_token")
@Getter
@Setter
public class VerificationToken {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(length = 255)
    private String token;

    @Column(name = "user_id", nullable = false)
    private Long userId;
}
