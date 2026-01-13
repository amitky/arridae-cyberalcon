package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubSubscriptionUrlResponse {
    private Long subSubscriptionId;
    private String subscriptionCode;
    private String subSubscriptionCode;
    private String externalUrl;
}
