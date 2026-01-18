package com.cyberalcon.client_management.subscription_module.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class ClientSubscriptionId implements Serializable {
    private Long clientId;
    private Long subscriptionId;
}
