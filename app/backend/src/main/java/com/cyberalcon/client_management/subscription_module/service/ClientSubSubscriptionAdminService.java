package com.cyberalcon.client_management.subscription_module.service;

import java.util.List;

public interface ClientSubSubscriptionAdminService {
    void assignSubSubscriptions(
            Long clientId,
            Long subscriptionId,
            List<Long> subSubscriptionIds
    );
}

