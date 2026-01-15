package com.cyberalcon.client_management.subscription_module.service;


import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlResponse;

import java.util.List;

public interface ClientSubSubscriptionService {

    List<SubSubscriptionResponse> getSubSubscriptions(
            Long clientId,
            String subscriptionCode
    );

    SubSubscriptionUrlResponse getExternalUrl(SubSubscriptionUrlRequest request);
}
