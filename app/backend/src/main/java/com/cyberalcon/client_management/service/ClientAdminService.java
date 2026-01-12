package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.CreateClientRequest;

public interface ClientAdminService {
    Long createClient(CreateClientRequest request);
}
