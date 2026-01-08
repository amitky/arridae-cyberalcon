package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientSubscriptionDto;

import java.util.List;

public interface ClientDashboardService {

    List<ClientSubscriptionDto> getClientSubscriptions(String username);
}
