package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClientSubscriptionResponse {
    private Long id;
    private String code;
    private String name;
    private String externalUrl;
}
