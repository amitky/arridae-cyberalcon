package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.dto.ClientSubscriptionWithModulesResponse;

import java.util.List;

public interface ClientSubscriptionService {

    List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId);

    List<ClientSubscriptionWithModulesResponse> getClientSubscriptionsWithModules(Long clientId);
}
