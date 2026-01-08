package com.cyberalcon.client_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_subscriptions")
@IdClass(UserSubscriptionId.class)
@Getter
@Setter
public class UserSubscription {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "subscription_id")
    private Long subscriptionId;
}
