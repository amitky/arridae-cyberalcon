package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.CreateClientRequest;

public interface ClientAdminService {
    Long createClient(CreateClientRequest request);
}
