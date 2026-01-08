package com.cyberalcon.client_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "credentials")
@Getter
@Setter
public class Credentials {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(length = 50)
    private String uuid;

    @Column(name = "object_id", nullable = false, length = 50)
    private String objectId;

    @Column(name = "object_type", nullable = false, length = 50)
    private String objectType;

    @Column(name = "subscription_code", nullable = false, length = 100)
    private String subscriptionCode;

    @Column(length = 100)
    private String username;

    @Column(length = 100)
    private String pwd;
}
