package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientRedirectResponse {

    private String redirectUrl;      // Final URL from external system
    private String clientCode;       // Client context
    private String subscriptionCode;
    private String subSubscriptionCode;
}

