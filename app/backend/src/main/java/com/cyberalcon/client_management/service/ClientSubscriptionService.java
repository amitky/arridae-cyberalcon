package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.SubSubscriptionDto;

import java.util.List;

public interface ClientSubscriptionService {

    List<SubSubscriptionDto> getSubSubscriptions(
            String username,
            String subscriptionCode
    );
}
