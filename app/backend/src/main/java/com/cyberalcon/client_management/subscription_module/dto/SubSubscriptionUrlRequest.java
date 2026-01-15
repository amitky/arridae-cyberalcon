package com.cyberalcon.client_management.subscription_module.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubSubscriptionUrlRequest {

    @NotNull
    private Long subSubscriptionId;

    @NotBlank
    private String subscriptionCode;

    @NotBlank
    private String subSubscriptionCode;
}
