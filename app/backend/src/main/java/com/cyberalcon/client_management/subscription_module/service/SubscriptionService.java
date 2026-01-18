package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubscriptionWithSubModulesDropdownResponse;

import java.util.List;

public interface SubscriptionService {

    List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId);

    List<ClientSubscriptionWithModulesResponse> getClientSubscriptionsWithModules(Long clientId);

//    List<SubscriptionWithSubModulesDropdownResponse> getSubscriptionsForDropdown();

    List<SubscriptionWithSubModulesDropdownResponse> getSubscriptionsWithSubModulesForDropdown();
}
