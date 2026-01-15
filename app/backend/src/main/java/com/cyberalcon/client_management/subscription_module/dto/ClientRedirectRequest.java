package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientRedirectRequest {

    private String subscriptionCode;        // SIM / APM / etc.
    private String subSubscriptionCode;     // optional
}
