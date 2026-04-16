package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubSubscriptionResponse {
    private Long id;
    private String code;
    private String name;
    private String icon;
    private String description;
    private String externalUrl;

    public SubSubscriptionResponse(String code, String description, String externalUrl, String icon, Long id, String name) {
        this.code = code;
        this.description = description;
        this.externalUrl = externalUrl;
        this.icon = icon;
        this.id = id;
        this.name = name;
    }
}

