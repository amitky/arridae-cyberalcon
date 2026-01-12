package com.cyberalcon.client_management.service;

import java.util.List;

public interface ClientSubSubscriptionAdminService {
    void assignSubSubscriptions(
            Long clientId,
            Long subscriptionId,
            List<Long> subSubscriptionIds
    );
}

