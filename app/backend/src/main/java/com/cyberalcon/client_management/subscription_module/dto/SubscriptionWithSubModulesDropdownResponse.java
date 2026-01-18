package com.cyberalcon.client_management.subscription_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SubscriptionWithSubModulesDropdownResponse {
    private Long id;
    private String code;
    private String name;
    private List<SubSubscriptionDropdownResponse> subSubscriptions;
}
