package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubSubscriptionResponse {

    private Long id;
    private String code;
    private String name;
    private String externalAppUrl; // client-specific URL
}
