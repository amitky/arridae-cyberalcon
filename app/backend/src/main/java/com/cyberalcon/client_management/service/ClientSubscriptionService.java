package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;

import java.util.List;

public interface ClientSubscriptionService {

    List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId);
}
