package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubscriptionDropdownResponse;

import java.util.List;

public interface ClientSubscriptionService {

    List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId);

    List<ClientSubscriptionWithModulesResponse> getClientSubscriptionsWithModules(Long clientId);

    List<SubscriptionDropdownResponse> getSubscriptionsForDropdown();
}
