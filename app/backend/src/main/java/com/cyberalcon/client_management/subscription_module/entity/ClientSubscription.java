package com.cyberalcon.client_management.subscription_module.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "client_subscription")
@IdClass(ClientSubscriptionId.class)
@Getter
@Setter
public class ClientSubscription {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @Id
    @Column(name = "subscription_id")
    private Long subscriptionId;
}
