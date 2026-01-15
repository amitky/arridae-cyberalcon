package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ClientSubscriptionWithModulesResponse {
    private Long subscriptionId;
    private String subscriptionCode;
    private String subscriptionName;
    private String subscriptionUrl;
    private List<SubSubscriptionResponse> subSubscriptions;
}
