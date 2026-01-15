package com.cyberalcon.client_management.subscription_module.service;

import java.util.List;

public interface ClientSubscriptionAdminService {
    void assignSubscriptions(Long clientId, List<Long> subscriptionIds);
}
