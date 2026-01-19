package com.cyberalcon.client_management.client_module.dto;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateClientResponse {

    private Long clientId;
    private String clientName;
    private String email;

    private List<ClientSubscriptionWithModulesResponse> subscriptions;
}
