package com.cyberalcon.client_management.service;


import com.cyberalcon.client_management.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.dto.SubSubscriptionUrlResponse;

import java.util.List;

public interface ClientSubSubscriptionService {

    List<SubSubscriptionResponse> getSubSubscriptions(
            Long clientId,
            String subscriptionCode
    );

    SubSubscriptionUrlResponse getExternalUrl(SubSubscriptionUrlRequest request);
}
