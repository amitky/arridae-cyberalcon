package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.SubSubscriptionResponse;
import java.util.List;

public interface ClientSubSubscriptionService {

    List<SubSubscriptionResponse> getSubSubscriptions(
            Long clientId,
            String subscriptionCode
    );
}
